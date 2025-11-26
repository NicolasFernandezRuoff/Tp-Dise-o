package ar.edu.utn.frba.dds.metaMapa.models.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Getter;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
@JsonIgnoreProperties(ignoreUnknown = true)
public class PageDTO<T> {
    private List<T> content;
    private int totalPages;
    private long totalElements;
    private int number; // página actual
    private int size;
}