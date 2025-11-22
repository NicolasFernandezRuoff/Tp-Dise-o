package ar.edu.utn.frba.dds.metaMapa.controllers.viejos;
/* 
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ResponseBody;

import java.util.Map;


 // Controller temporal para debugging de OAuth2/SSO
 //Muestra información detallada sobre los atributos que llegan desde Casdoor
  
@Controller
public class DebugController {

    @GetMapping("/oauth2/debug")
    @ResponseBody
    public String debugOAuth2(@AuthenticationPrincipal OAuth2User principal) {
        if (principal == null) {
            return "<h1>No estás autenticado con OAuth2</h1><a href='/oauth2/authorization/casdoor'>Iniciar sesión con SSO</a>";
        }

        StringBuilder html = new StringBuilder();
        html.append("<html><head><title>Debug OAuth2</title><style>");
        html.append("body { font-family: Arial, sans-serif; margin: 20px; background: #f5f5f5; }");
        html.append("h1 { color: #333; }");
        html.append("table { border-collapse: collapse; width: 100%; max-width: 800px; background: white; }");
        html.append("th, td { border: 1px solid #ddd; padding: 12px; text-align: left; }");
        html.append("th { background-color: #4CAF50; color: white; }");
        html.append("tr:nth-child(even) { background-color: #f2f2f2; }");
        html.append("code { background: #eee; padding: 2px 6px; border-radius: 3px; }");
        html.append("</style></head><body>");
        
        html.append("<h1>🔍 Debug de OAuth2 - Atributos de Casdoor</h1>");
        html.append("<p><strong>Usuario autenticado exitosamente con SSO</strong></p>");
        
        html.append("<h2>Atributos recibidos desde Casdoor:</h2>");
        html.append("<table>");
        html.append("<tr><th>Atributo</th><th>Valor</th></tr>");
        
        Map<String, Object> attributes = principal.getAttributes();
        for (Map.Entry<String, Object> entry : attributes.entrySet()) {
            html.append("<tr>");
            html.append("<td><strong>").append(entry.getKey()).append("</strong></td>");
            html.append("<td><code>").append(entry.getValue()).append("</code></td>");
            html.append("</tr>");
        }
        
        html.append("</table>");
        
        html.append("<h2>Información importante:</h2>");
        html.append("<ul>");
        html.append("<li><strong>Principal Name:</strong> ").append(principal.getName()).append("</li>");
        html.append("<li><strong>Email extraído:</strong> ").append(attributes.get("email")).append("</li>");
        html.append("<li><strong>Nombre extraído:</strong> ").append(attributes.get("name")).append("</li>");
        html.append("</ul>");
        
        html.append("<h2>¿Qué hacer con esta información?</h2>");
        html.append("<ol>");
        html.append("<li>Verifica que el <strong>email</strong> coincida EXACTAMENTE con el email que usaste para crear tu usuario</li>");
        html.append("<li>Si el email es diferente, debes actualizar el email en tu base de datos o en Casdoor</li>");
        html.append("<li>Si el email es correcto pero sigue fallando, revisa los logs del servidor</li>");
        html.append("</ol>");
        
        html.append("<p><a href='/'>Volver al inicio</a> | <a href='/logout'>Cerrar sesión</a></p>");
        
        html.append("</body></html>");
        
        return html.toString();
    }
}
*/
