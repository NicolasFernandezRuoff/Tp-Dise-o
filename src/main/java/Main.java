import ar.edu.utn.frba.dds.domain.ManipuladorCSV;

public class Main {
    public static void main(String[] args) {
        ManipuladorCSV archivo = new ManipuladorCSV();
        archivo.leerArchivo("C:\\Users\\PC\\Desktop\\Progrmacion\\dienio\\2025-tpa-mi-no-grupo-20\\src\\main\\resources\\desastres_tecnologicos_argentina.csv");
    }
}