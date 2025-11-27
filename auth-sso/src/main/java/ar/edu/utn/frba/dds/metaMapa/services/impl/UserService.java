package ar.edu.utn.frba.dds.metaMapa.services.impl;

import ar.edu.utn.frba.dds.metaMapa.exceptions.EmailNotFoundException;
import ar.edu.utn.frba.dds.metaMapa.exceptions.UserNotFoundException;
import ar.edu.utn.frba.dds.metaMapa.models.entities.Usuario;
import ar.edu.utn.frba.dds.metaMapa.models.entities.dtos.UserRegisterOutputDTO;
import ar.edu.utn.frba.dds.metaMapa.models.repositories.UserRepository;
import ar.edu.utn.frba.dds.metaMapa.services.interfaces.IUserService;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
public class UserService implements IUserService {
    private final UserRepository userRepository;

    public UserService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @Override
    public Usuario findIfExistUserByEmail(String email) {
        Optional<Usuario> userOpt = userRepository.findByEmail(email);
        if(userOpt.isEmpty()) throw new EmailNotFoundException(email);

        return userOpt.get();
    }

    @Override
    public UserRegisterOutputDTO findUserByEmailToDTO(String email) {
        Usuario usuario = this.findIfExistUserByEmail(email);

        return UserRegisterOutputDTO.builder()
                .email(usuario.getEmail())
                .id(usuario.getId())
                .nombre(usuario.getNombre())
                .apellido(usuario.getApellido())
                .rol(usuario.getRol())
                .build();
    }

    @Override
    public UserRegisterOutputDTO findUserByIdToDTO(Long id) {
        Optional<Usuario> userOpt = userRepository.findById(id);
        if(userOpt.isEmpty()) throw new UserNotFoundException(id);

        Usuario usuario = userOpt.get();
        return UserRegisterOutputDTO.builder()
                .email(usuario.getEmail())
                .id(usuario.getId())
                .nombre(usuario.getNombre())
                .apellido(usuario.getApellido())
                .rol(usuario.getRol())
                .build();
    }


}
