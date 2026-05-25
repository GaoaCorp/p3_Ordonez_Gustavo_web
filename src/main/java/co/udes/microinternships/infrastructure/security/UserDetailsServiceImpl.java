package co.udes.microinternships.infrastructure.security;

import co.udes.microinternships.domain.model.role.Permission;
import co.udes.microinternships.domain.model.role.Role;
import co.udes.microinternships.domain.model.user.User;
import co.udes.microinternships.domain.port.out.UserRepositoryPort;
import co.udes.microinternships.domain.vo.Email;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashSet;
import java.util.Set;

/**
 * Adapta nuestro modelo de dominio al contrato UserDetailsService de Spring Security.
 *
 * Mapea Roles → ROLE_{nombre} y Permission.code() → autoridad simple, de modo
 * que Thymeleaf y los @PreAuthorize puedan usar tanto hasRole(...) como hasAuthority(...).
 */
@Service
public class UserDetailsServiceImpl implements UserDetailsService {

    private final UserRepositoryPort userRepository;

    public UserDetailsServiceImpl(UserRepositoryPort userRepository) {
        this.userRepository = userRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public UserDetails loadUserByUsername(String email) throws UsernameNotFoundException {
        User user = userRepository.findByEmail(Email.of(email))
                .orElseThrow(() -> new UsernameNotFoundException("Usuario no encontrado: " + email));

        Set<GrantedAuthority> authorities = new HashSet<>();
        for (Role role : user.getRoles()) {
            authorities.add(new SimpleGrantedAuthority("ROLE_" + role.getName()));
            for (Permission p : role.getPermissions()) {
                authorities.add(new SimpleGrantedAuthority(p.code()));
            }
        }

        boolean enabled = user.canLogin();
        return new org.springframework.security.core.userdetails.User(
                user.getEmail().value(),
                user.getPassword().value(),
                enabled,
                true,    // account non expired
                true,    // credentials non expired
                enabled, // account non locked (si no puede login, lo tratamos como locked)
                authorities
        );
    }
}
