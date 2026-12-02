<div align="center">
 Hotel Ratings --- Microservices

**A Spring Boot microservices backend for managing users, hotels, and
ratings.**

Built with Java 17, Spring Boot, Spring Cloud, Auth0, MySQL, MongoDB,
and Redis.

[![Java](https://img.shields.io/badge/Java-17-orange?logo=openjdk)](https://www.oracle.com/java/)
[![Spring
Boot](https://img.shields.io/badge/Spring%20Boot-3.4.9-6DB33F?logo=springboot)](https://spring.io/projects/spring-boot)
[![Spring
Cloud](https://img.shields.io/badge/Spring%20Cloud-2024.x-6DB33F?logo=spring)](https://spring.io/projects/spring-cloud)
[![Security](https://img.shields.io/badge/Security-Auth0%20%2B%20JWT-orange?logo=auth0)](https://auth0.com/)
[![Databases](https://img.shields.io/badge/Databases-MySQL%20%7C%20MongoDB-blue)](https://www.mysql.com/)
</div>

------------------------------------------------------------------------

## Overview

Hotel Ratings is a backend application organized as independently
runnable Spring Boot services. It separates user management, hotel
management, and rating management, while Spring Cloud components provide
service discovery, centralized configuration, and a common API entry
point.

Clients send requests through the **API Gateway**. The Gateway routes
requests to the appropriate service using **Eureka service discovery**.
The Gateway and each business service validate Auth0-issued JWT access
tokens. Services also communicate with one another through REST clients
when they need related data or need to coordinate operations.

The project demonstrates service decomposition, centralized
configuration, distributed request routing, token-based security,
service-to-service communication, and fault-tolerance patterns.

## Architecture

``` mermaid
flowchart TB
    Client[Client / Postman]
    Auth0[Auth0<br/>Issues JWT access token]
    Gateway[API Gateway<br/>:8083]
    Eureka[Eureka Service Registry<br/>:8761]
    Config[Spring Cloud Config Server<br/>:8084]
    Redis[(Redis<br/>Docker :6379)]

    User[User Service<br/>:8080]
    Hotel[Hotel Service<br/>:8081]
    Rating[Rating Service<br/>:8082]

    MySQLUser[(MySQL)]
    MySQLHotel[(MySQL)]
    Mongo[(MongoDB)]

    Client -->|Obtain access token| Auth0
    Client -->|Bearer token + API request| Gateway
    Gateway --> Redis
    Gateway --> Eureka
    Eureka -. service discovery .-> User
    Eureka -. service discovery .-> Hotel
    Eureka -. service discovery .-> Rating
    Gateway --> User
    Gateway --> Hotel
    Gateway --> Rating

    Config -. external configuration .-> Gateway
    Config -. external configuration .-> User
    Config -. external configuration .-> Hotel
    Config -. external configuration .-> Rating

    User --> MySQLUser
    Hotel --> MySQLHotel
    Rating --> Mongo

    User <-->|REST calls| Hotel
    User <-->|REST calls| Rating
    Hotel <-->|REST calls| Rating
```

### Services and responsibilities

  --------------------------------------------------------------------------
  Component                                     Port Responsibility
  --------------------- ---------------------------- -----------------------
  API Gateway                                 `8083` Common API entry point,
                                                     JWT validation, service
                                                     routing, Redis-backed
                                                     request rate limiting,
                                                     and gateway
                                                     circuit-breaker/retry
                                                     filters.

  User Service                                `8080` Synchronizes and
                                                     manages application
                                                     user profiles;
                                                     retrieves user details
                                                     together with related
                                                     rating and hotel
                                                     information.

  Hotel Service                               `8081` Creates, reads,
                                                     updates, and deletes
                                                     hotel records;
                                                     communicates with the
                                                     Rating Service for
                                                     related operations.

  Rating Service                              `8082` Creates, reads, and
                                                     deletes ratings;
                                                     validates the
                                                     associated user and
                                                     hotel through
                                                     service-to-service
                                                     calls.

  Service Registry                            `8761` Registers services and
  (Eureka)                                           supports
                                                     discovery-based
                                                     routing.

  Config Server                               `8084` Reads centralized
                                                     service configuration
                                                     from the external Git
                                                     configuration
                                                     repository.

  Redis                                       `6379` Supports the API
                                                     Gateway's request rate
                                                     limiter. Run locally
                                                     using Docker.
  --------------------------------------------------------------------------

### Data storage

  -----------------------------------------------------------------------
  Service                 Storage                 Purpose
  ----------------------- ----------------------- -----------------------
  User Service            MySQL                   Persists user profile
                                                  records.

  Hotel Service           MySQL                   Persists hotel records.

  Rating Service          MongoDB                 Persists rating
                                                  documents in the
                                                  `user_ratings`
                                                  collection; the
                                                  configured database is
                                                  `hotelratingsdb`.

  API Gateway             Redis                   Stores rate-limiter
                                                  state.
  -----------------------------------------------------------------------

Each service owns its own persistence configuration. The User and Hotel
services use separate JDBC connection URLs; the Rating Service uses a
MongoDB connection URI.

## Technology stack

-   **Language:** Java 17
-   **Application framework:** Spring Boot 3.4.9
-   **Microservices infrastructure:** Spring Cloud Config, Spring Cloud
    Gateway, Netflix Eureka
-   **Security:** Spring Security OAuth2 Resource Server, Auth0 JWT
-   **Databases:** MySQL, MongoDB
-   **Caching / rate-limiter backend:** Redis
-   **Resilience:** Resilience4j circuit breakers, retries, and rate
    limiting
-   **Service communication:** REST using `RestTemplate`-based clients
-   **Build tool:** Maven
-   **API verification:** Postman

> Spring Cloud dependency versions are declared in the individual Maven
> modules. The project currently uses Spring Cloud `2024.0.2` in the
> Gateway, Config Server, and Service Registry modules, and `2024.0.0`
> in the three business-service modules.

## Authentication and authorization

The application uses Auth0 as its identity provider. A client obtains an
access token from Auth0 and sends it with API requests:

``` http
Authorization: Bearer <ACCESS_TOKEN>
```

The API Gateway validates the JWT before routing the request. The
downstream business services also validate the token independently. The
configured validation checks the token issuer and required audience.
Auth0 permissions are mapped to Spring Security authorities and used to
protect service endpoints.

### Permission model

  -----------------------------------------------------------------------
  Permission                          Access
  ----------------------------------- -----------------------------------
  `read:hotels`                       Read hotel endpoints.

  `write:hotels`                      Create, update, and delete hotel
                                      records.

  `read:ratings`                      Read rating endpoints.

  `write:ratings`                     Create ratings.

  `manage:ratings`                    Delete ratings.

  `manage:users`                      Read other users and perform
                                      user-management operations.
  -----------------------------------------------------------------------

The authenticated user's own profile endpoints (`GET /users/me` and
`PUT /users/me`) require an authenticated request. Other user-management
endpoints require `manage:users`.

### Service-to-service requests

Services use REST clients to retrieve related information and coordinate
operations. Where a downstream request needs the caller's identity and
permissions, the incoming bearer token is forwarded with the internal
request. For example, rating creation resolves the authenticated user's
application profile and verifies the referenced hotel before persisting
the rating.

## API reference

All routes below are exposed through the API Gateway at:

``` text
http://localhost:8083
```

Every request must include a valid Auth0 access token with the required
permission.

### User Service

Base path: `/users`

  -------------------------------------------------------------------------
  Method            Endpoint            Purpose           Required access
  ----------------- ------------------- ----------------- -----------------
  `PUT`             `/users/me`         Synchronize the   Authenticated
                                        authenticated     
                                        user's profile    
                                        with the          
                                        application       
                                        database.         

  `GET`             `/users/me`         Retrieve the      Authenticated
                                        authenticated     
                                        user's profile.   

  `GET`             `/users/{userId}`   Retrieve a user   `manage:users`
                                        with related      
                                        rating and hotel  
                                        information.      

  `GET`             `/users`            Retrieve all      `manage:users`
                                        users.            

  `DELETE`          `/users/{userId}`   Delete a user.    `manage:users`
  -------------------------------------------------------------------------

### Hotel Service

Base path: `/hotels`

  ---------------------------------------------------------------------------
  Method            Endpoint              Purpose           Required access
  ----------------- --------------------- ----------------- -----------------
  `POST`            `/hotels`             Create a hotel.   `write:hotels`

  `GET`             `/hotels`             Retrieve all      `read:hotels`
                                          hotels.           

  `GET`             `/hotels/{hotelId}`   Retrieve a hotel  `read:hotels`
                                          by ID.            

  `PUT`             `/hotels/{hotelId}`   Update a hotel.   `write:hotels`

  `DELETE`          `/hotels/{hotelId}`   Delete a hotel.   `write:hotels`
  ---------------------------------------------------------------------------

Example hotel request body:

``` json
{
  "hotelName": "Example Hotel",
  "hotelLocation": "Bhopal",
  "hotelAbout": "A sample hotel description"
}
```

### Rating Service

Base path: `/ratings`

  ------------------------------------------------------------------------------------
  Method            Endpoint                      Purpose           Required access
  ----------------- ----------------------------- ----------------- ------------------
  `POST`            `/ratings`                    Create a rating   `write:ratings`
                                                  for a hotel using 
                                                  the authenticated 
                                                  user's profile.   

  `GET`             `/ratings`                    Retrieve all      `read:ratings`
                                                  ratings.          

  `GET`             `/ratings/hotels/{hotelId}`   Retrieve ratings  `read:ratings`
                                                  for a hotel.      

  `GET`             `/ratings/users/{userId}`     Retrieve ratings  `read:ratings`
                                                  for a user.       

  `DELETE`          `/ratings/users/{userId}`     Delete ratings    `manage:ratings`
                                                  associated with a 
                                                  user.             

  `DELETE`          `/ratings/hotels/{hotelId}`   Delete ratings    `manage:ratings`
                                                  associated with a 
                                                  hotel.            
  ------------------------------------------------------------------------------------

Example rating request body:

``` json
{
  "hotelId": "HOTEL_ID",
  "rating": 5,
  "feedback": "A comfortable stay."
}
```

The `userId` is not supplied in the create-rating request. The service
derives the application user from the authenticated JWT and validates
the hotel through the Hotel Service.

### Response format

Successful User, Hotel, and Rating responses use a common response
structure containing fields such as `timestamp`, `status`, `success`,
`message`, `data`, and `path`. Delete operations return `204 No Content`
when successful. Error responses are handled by service-level exception
handlers and gateway fallback endpoints.

## Local setup

### Prerequisites

Install or prepare the following before starting the services:

-   Java Development Kit (JDK) 17
-   Maven (or use the Maven Wrapper included in each module)
-   MySQL
-   MongoDB
-   Docker Desktop (for the local Redis container)
-   An Auth0 tenant, API, and access token with the permissions required
    by the endpoints
-   Access to the external Git configuration repository

### 1. Prepare databases

Create or select the MySQL databases used by the User Service and Hotel
Service. Configure a separate JDBC URL for each service.

Make sure the MongoDB instance is reachable. The Rating Service is
configured to use the database `hotelratingsdb`.

The MySQL username is currently set to `root` in the service
configuration. If your local MySQL username is different, update the
relevant service configuration or adjust it to use an environment
variable.

### 2. Configure environment variables

The application uses environment-variable placeholders rather than
storing database passwords, Auth0 settings, or the Config Server Git URI
directly in the service configuration.

Set the following variables in the **IntelliJ IDEA Run Configuration for
the relevant application**. Use your own local values; do not commit
credentials.

  -----------------------------------------------------------------------
  Environment variable    Configure for           Value
  ----------------------- ----------------------- -----------------------
  `GIT_URI`               Config Server           Git URL of the external
                                                  configuration
                                                  repository.

  `AUTH0_ISSUER_URI`      API Gateway and all     Auth0 issuer URL for
                          three business services your tenant.

  `AUTH0_AUDIENCE`        API Gateway and all     Audience configured for
                          three business services your Auth0 API.

  `DB_URL`                User Service            JDBC URL of the User
                                                  Service MySQL database.

  `DB_PASSWORD`           User Service            Password for the
                                                  configured MySQL user.

  `DB_URL`                Hotel Service           JDBC URL of the Hotel
                                                  Service MySQL database.

  `DB_PASSWORD`           Hotel Service           Password for the
                                                  configured MySQL user.

  `DB_URL`                Rating Service          MongoDB connection URI.
  -----------------------------------------------------------------------

`DB_URL` is intentionally service-specific: use the MySQL JDBC URL in
the User and Hotel Service run configurations, and the MongoDB URI in
the Rating Service run configuration. The property placeholders in the
application configuration are `${git_uri}`, `${auth0_issuer-uri}`,
`${auth0_audience}`, `${db_url}`, and `${db_password}`.

### 3. Start Redis with Docker

The API Gateway expects Redis at `localhost:6379`.

``` bash
docker run --name hotelratings-redis -p 6379:6379 -d redis:7-alpine
```

Check that the container is running:

``` bash
docker ps
```

If the container already exists, start it instead of creating another:

``` bash
docker start hotelratings-redis
```

### 4. Start the applications

Run each Spring Boot application from its own module directory. Start
the infrastructure components first, then the business services, and
finally the Gateway.

**Recommended startup order**

1.  Config Server --- `8084`
2.  Service Registry (Eureka) --- `8761`
3.  User Service --- `8080`
4.  Hotel Service --- `8081`
5.  Rating Service --- `8082`
6.  API Gateway --- `8083`

Run each application in IntelliJ IDEA using its main application class,
making sure its Run Configuration contains the required environment
variables.

Alternatively, from a terminal, use the Maven Wrapper in each module
directory:

``` bash
# Config Server
cd ConfigServer/ConfigServer
mvnw.cmd spring-boot:run

# Service Registry (open a separate terminal)
cd ServiceRegistry/ServiceRegistry
mvnw.cmd spring-boot:run

# User Service (open a separate terminal)
cd "User Service/User-Service"
mvnw.cmd spring-boot:run

# Hotel Service (open a separate terminal)
cd HotelService/HotelService
mvnw.cmd spring-boot:run

# Rating Service (open a separate terminal)
cd RatingService/RatingService
mvnw.cmd spring-boot:run

# API Gateway (open a separate terminal)
cd ApiGateway/ApiGateway
mvnw.cmd spring-boot:run
```

On macOS or Linux, use `./mvnw spring-boot:run` instead of
`mvnw.cmd spring-boot:run`.

The Config Server must be able to clone/read the configured Git
repository. The business services and Gateway import configuration from
`http://localhost:8084`. The Gateway uses Eureka to resolve the
registered business services.

### 5. Verify startup

-   Eureka dashboard: `http://localhost:8761`
-   Config Server: `http://localhost:8084`
-   API Gateway base URL: `http://localhost:8083`

Check that the business services and Gateway appear as registered
instances in Eureka before testing requests through the Gateway.

## Testing with Postman

1.  Obtain an Auth0 access token for the configured API audience and
    required permissions.
2.  Set the request URL to `http://localhost:8083` followed by the
    endpoint path.
3.  In Postman, open **Authorization** and select **Bearer Token**.
4.  Paste the access token.
5.  Select the HTTP method and provide a JSON body for `POST` or `PUT`
    requests where required.
6.  Send the request and verify the HTTP status and response body.

Example:

``` http
GET http://localhost:8083/hotels
Authorization: Bearer <ACCESS_TOKEN>
```

For a `POST /ratings` request, include a valid `hotelId`, rating value,
and feedback in the JSON body. The service resolves the user from the
JWT; do not send a user ID in the request body.

For authorization testing, use tokens with the appropriate Auth0
permissions. A valid token without the required permission should not be
treated as an authorized request.

## Fault tolerance and operational behavior

The project includes the following resilience mechanisms:

-   **Gateway circuit breakers:** Separate Resilience4j circuit breakers
    are configured for the User, Hotel, and Rating routes.
-   **Gateway retries:** Gateway routes define retry filters for
    downstream requests.
-   **Gateway rate limiting:** Redis-backed request rate limiting uses
    an IP-based key resolver.
-   **Service-level resilience:** Resilience4j circuit breakers and
    retry configurations are used for selected inter-service calls. A
    rate limiter is also applied to the User Service endpoint that
    retrieves a user with related service data.
-   **Fallback responses:** Gateway fallback endpoints return
    `503 Service Unavailable` responses when the corresponding
    downstream route is unavailable. Selected service-to-service calls
    also have fallback handling.
-   **Health endpoints:** Actuator health endpoints are exposed by the
    business services.

These mechanisms improve handling of transient downstream failures; they
do not guarantee availability or replace production monitoring and
deployment practices.

## Repository structure

``` text
Microservices/
├── ApiGateway/
│   └── ApiGateway/
├── ConfigServer/
│   └── ConfigServer/
├── ServiceRegistry/
│   └── ServiceRegistry/
├── User Service/
│   └── User-Service/
├── HotelService/
│   └── HotelService/
├── RatingService/
│   └── RatingService/
└── .gitignore
```

Each application is an independent Maven project with its own `pom.xml`,
source code, and application configuration.

## External configuration repository

The Config Server reads service configuration from:

[Hotel Ratings Microservices
Config](https://github.com/rajgour548/Hotel-Ratings-Microservices-Config)

The repository contains configuration files for the Gateway, Config
Server, User Service, Hotel Service, and Rating Service. The Config
Server's `GIT_URI` environment variable points to this repository.

## Security and configuration notes

-   Never commit Auth0 secrets, database passwords, private MongoDB
    connection strings, or other credentials.
-   Keep local values in IntelliJ Run Configurations or another
    appropriate secret-management mechanism.
-   Use an Auth0 access token intended for this API, with the correct
    issuer, audience, and permissions.
-   The Gateway and downstream services both validate JWTs; passing the
    Gateway does not bypass service-level authorization.
-   The local setup uses localhost addresses and is intended for
    development and testing. Production deployment requires
    environment-specific service URLs, secure secret management, TLS,
    network controls, and operational monitoring.

## Current scope

This repository contains the User, Hotel, and Rating business services
together with the API Gateway, Eureka Service Registry, and Spring Cloud
Config Server. It also includes JWT-based security, REST-based
inter-service communication, Redis-backed Gateway rate limiting, and
Resilience4j configurations.

The project is focused on backend microservices implementation and API
testing. Requests can be exercised with Postman; a separate frontend
application is not included in this repository.

------------------------------------------------------------------------

<div align="center">
**Built to practice and demonstrate Java backend development with Spring
Boot and microservices.**
</div>
