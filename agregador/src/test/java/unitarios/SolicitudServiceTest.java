//package unitarios;
//
//import ar.edu.utn.frba.dds.MetaMapa.exceptions.CaracteresObligatoriosException;
//import ar.edu.utn.frba.dds.MetaMapa.hechos.Categoria;
//import ar.edu.utn.frba.dds.MetaMapa.hechos.Hecho;
//import ar.edu.utn.frba.dds.MetaMapa.hechos.OrigenHecho;
//import ar.edu.utn.frba.dds.MetaMapa.hechos.Ubicacion;
//import ar.edu.utn.frba.dds.MetaMapa.solicitud.SolicitudDeEliminacion;
//import ar.edu.utn.frba.dds.metaMapa.models.dtos.SolicitudDeEliminacionDTO;
//import ar.edu.utn.frba.dds.metaMapa.repository.IHechoRepository;
//import ar.edu.utn.frba.dds.metaMapa.repository.ISolicitudRepository;
//import ar.edu.utn.frba.dds.metaMapa.service.impl.SolicitudService;
//import ar.edu.utn.frba.dds.metaMapa.service.interfaces.ISolicitudService;
//import org.junit.jupiter.api.AfterEach;
//import org.junit.jupiter.api.BeforeEach;
//import org.junit.jupiter.api.Test;
//import reactor.test.StepVerifier;
//import org.mockito.Mockito;
//import reactor.core.publisher.Mono;
//
//import java.time.LocalDate;
//
//public class SolicitudServiceTest {
//    ISolicitudService solicitudService;
//    IHechoRepository hechoRepository;
//    ISolicitudRepository solicitudRepository;
//
//    @BeforeEach
//    public void setUp() {
//        solicitudRepository = Mockito.mock(ISolicitudRepository.class);
//        hechoRepository = Mockito.mock(IHechoRepository.class);
//        solicitudService = new SolicitudService(solicitudRepository, hechoRepository);
//    }
//
//    @Test
//    public void postSolicitud() throws CaracteresObligatoriosException {
//        // Arrange
//        Long id = 1L;
//        String motivo = "No hay pol que";
//
//        SolicitudDeEliminacionDTO soliDTO = new SolicitudDeEliminacionDTO();
//        soliDTO.setIdHecho(id);
//        soliDTO.setMotivoDeEliminacion("Porque se me canto");
//
//        Hecho hecho = Hecho.builder()
//                .id(id)
//                .titulo("Título de prueba")
//                .descripcion("Descripción de prueba")
//                .categoria(new Categoria("Denuncia"))
//                .ubicacion(new Ubicacion("-34.6", "-58.4"))
//                .fechaAcontecimiento(LocalDate.now())
//                .origen(OrigenHecho.INTERMEDIARIA)
//                .build();
//
//        SolicitudDeEliminacion.caracteresMinimos = 10;
//        SolicitudDeEliminacion solicitudEsperada = new SolicitudDeEliminacion(hecho, motivo);
//
//        Mockito.when(hechoRepository.findById(id)).thenReturn(Mono.just(hecho));
//        Mockito.when(solicitudRepository.save(Mockito.any(SolicitudDeEliminacion.class)))
//                .thenReturn(Mono.just(solicitudEsperada));
//
//        // Act && Assert
//        StepVerifier.create(solicitudService.create(soliDTO))
//                .expectNextMatches(solicitud -> // Los resultados esperados:
//                        solicitud.getHecho().equals(hecho) &&
//                                solicitud.getMotivoDeEliminacion().equals(motivo)
//                )
//                .verifyComplete();
//
//        Mockito.verify(hechoRepository).findById(id);
//        Mockito.verify(solicitudRepository).save(Mockito.any(SolicitudDeEliminacion.class));
//    }
//
//}