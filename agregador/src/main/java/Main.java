//import ar.edu.utn.frba.dds.metaMapa.models.spam.SpamDetectorTFIDF;
//
//import java.util.List;
//
//public class Main {
//    public static void main(String[] args) {
//
//        List<String> corpus = List.of(
//                "Solicito la eliminación inmediata de información falsa que afecta mi imagen profesional.",
//                "Requiero que se borren los datos personales que se han divulgado sin mi consentimiento.",
//                "Formalmente exijo el retiro del contenido difamatorio que daña mi reputación.",
//                "Este material revela detalles íntimos sin autorización, violando mi derecho a la privacidad.",
//                "El video contiene información errónea que me perjudica emocional y laboralmente.",
//                "Se reporta un foco de incendio activo cerca de la zona sur, con riesgo para viviendas.",
//                "La comunidad ha detectado un derrame tóxico en el río que afecta la fauna local.",
//                "Se solicita información sobre las áreas afectadas por las inundaciones recientes.",
//                "Hay un accidente múltiple en la autopista que bloquea el tránsito hacia la ciudad.",
//                "Autoridades reportan aumento en la contaminación del aire por incendios forestales.",
//                "Se requiere ayuda para localizar a una persona desaparecida desde hace 3 días.",
//                "Denuncio la presencia de contaminación industrial que está dañando la salud pública.",
//                "Solicito acciones inmediatas ante la contaminación de los pozos de agua potable.",
//                "Esta zona presenta un nivel alto de riesgo por deslizamientos y necesita evacuación."
//        );
//
//        SpamDetectorTFIDF detector = new SpamDetectorTFIDF(corpus);
//
//        String texto1 = "Hola, solo quería comentar que esta página no me gusta y deberían cambiarla.";
//        String texto2 = "No entiendo por qué alguien subiría esto, me parece aburrido.";
//        String texto3 = "Por favor, borren esta información porque no me gusta, pero no tengo razones legales.";
//        String texto4 = "Este sitio es muy lento y la interfaz es fea.";
//        String texto5 = "0909090909090909";
//        System.out.println("Texto 1 es spam: " + detector.esSpam(texto1));
//        System.out.println("Texto 2 es spam: " + detector.esSpam(texto2));
//        System.out.println("Texto 3 es spam: " + detector.esSpam(texto3));
//        System.out.println("Texto 4 es spam: " + detector.esSpam(texto4));
//        System.out.println("Texto 5 es spam: " + detector.esSpam(texto5));
//    }
//}