@SpringBootTest
@TestPropertySource(locations = "classpath:application-test.properties")
class EstadisticaRepositoryTest {

    @Autowired
    private UsuarioRepository usuarioRepository;

    @Test
    void () {
        // Preparación
        Usuario u = new Usuario(null, "Mati", "mati@example.com");

        // Acción
        usuarioRepository.save(u);
        Usuario buscado = usuarioRepository.findByEmail("mati@example.com");

        // Verificación
        assertNotNull();
        assertEquals("", );
    }
}