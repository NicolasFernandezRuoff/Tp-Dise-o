package ar.edu.utn.frba.dds.metaMapa.models.repositories.converters;

import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

@Converter
public class ContraseniaAttributeConverter implements AttributeConverter<String, String> {

    private final BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();

    @Override
    public String convertToDatabaseColumn(String rawPassword) {
        if (rawPassword == null) return null;
        return encoder.encode(rawPassword); // genera el hash
    }

    @Override
    public String convertToEntityAttribute(String dbPassword) {
        // con BCrypt NO se puede desencriptar → devolvemos el hash tal cual
        return dbPassword;
    }
}