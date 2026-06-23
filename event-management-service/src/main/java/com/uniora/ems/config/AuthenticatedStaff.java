package com.uniora.ems.config;

import lombok.Getter;
import lombok.Setter;
import org.springframework.context.annotation.Scope;
import org.springframework.context.annotation.ScopedProxyMode;
import org.springframework.stereotype.Component;

/**
 * Request-scoped staff identity, populated by {@link StaffAuthInterceptor} from a "staff"-typed
 * JWT. Deliberately separate from the shared {@code AuthenticatedUser} bean - staff sessions
 * never populate that bean, so normal-user ownership checks elsewhere in this service simply
 * see no identity (and safely deny access) if a staff token is ever presented to a non-staff
 * endpoint.
 */
@Getter
@Setter
@Component
@Scope(scopeName = "request", proxyMode = ScopedProxyMode.TARGET_CLASS)
public class AuthenticatedStaff {
    private Long staffIdentityId;
    private String email;
}
