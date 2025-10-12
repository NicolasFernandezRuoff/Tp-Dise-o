package ar.edu.utn.frba.dds.metaMapa.service.impl;

import ar.edu.utn.frba.dds.metaMapa.models.dto.ContribuyenteDTO;
import ar.edu.utn.frba.dds.metaMapa.models.dto.UbicacionDTO.UbicacionDTO;
import ar.edu.utn.frba.dds.metaMapa.models.enums.Permisos;
import ar.edu.utn.frba.dds.metaMapa.models.enums.Rol;
import ar.edu.utn.frba.dds.metaMapa.service.IContribuyenteService;
import ar.edu.utn.frba.dds.metaMapa.service.IUsuariosService;
import org.springframework.context.annotation.Bean;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.util.ArrayList;
import java.util.List;


@Service
public class UsuarioService implements IUsuariosService, UserDetailsService {
    private final IContribuyenteService contribuyenteService;


    public UsuarioService( ContribuyenteService contribuyenteService ) {
        this.contribuyenteService = contribuyenteService;
    }

    @Override
    public UserDetails loadUserByUsername(String email) throws UsernameNotFoundException {
        ContribuyenteDTO usuario = this.contribuyenteService.obtenerContribuyentePorEmail(email)
                .block(); // bloquea hasta que llegue la respuesta

        if (usuario == null) {
            throw new UsernameNotFoundException("Usuario no encontrado con email: " + email);
        }

        List<GrantedAuthority> authorities = new ArrayList<>();
        usuario.getPermisos().forEach(permiso ->
                authorities.add(new SimpleGrantedAuthority(permiso.name()))
        );
        authorities.add(new SimpleGrantedAuthority("ROLE_" + usuario.getRol().name()));

        return User.withUsername(usuario.getEmail())  // usa email como username
                .password(usuario.getContraseña())
                .authorities(authorities)
                .build();
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Override
    public Mono<ContribuyenteDTO> crearUsuario(ContribuyenteDTO contribuyente, Boolean administrador) {
        this.cifradoContribuyente(contribuyente);
        if (administrador) {
            contribuyente.setRol(Rol.ADMIN);
            contribuyente.setPermisos(List.of(
                    Permisos.CREAR_FUENTE,
                    Permisos.CREAR_COLECCIONES,
                    Permisos.CREAR_ETIQUETAS
            ));
        } else {
            contribuyente.setRol(Rol.CONTRIBUYENTE);
            contribuyente.setPermisos(List.of());
        }

        return contribuyenteService.crearUsuario(contribuyente);
    }

    private ContribuyenteDTO cifradoContribuyente(ContribuyenteDTO contribuyenteDTO) {
        var encouder = new BCryptPasswordEncoder();
        contribuyenteDTO.setContraseña(encouder.encode(contribuyenteDTO.getContraseña()));
        return contribuyenteDTO;
    }



}
