
package com.raj.rating.config;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

import org.springframework.core.convert.converter.Converter;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.oauth2.jwt.Jwt;

public class Auth0JwtAuthoritiesConverter
        implements Converter<Jwt, Collection<GrantedAuthority>> {

    @Override
    public Collection<GrantedAuthority> convert(Jwt jwt) {

        Collection<GrantedAuthority> authorities = new ArrayList<>();

        List<String> permissions =
                jwt.getClaimAsStringList("permissions");

        if (permissions != null) {
            permissions.forEach(permission ->
                    authorities.add(
                            new SimpleGrantedAuthority(permission)
                    )
            );
        }

        return authorities;
    }
}
