package controle.seguranca;

import java.util.ArrayList;
import java.util.List;

/** Monta o menu lateral conforme o perfil. A permissão real é conferida no servidor (filtro e servlets). */
public final class MenuIntegra {
    private MenuIntegra() {
    }

    public static List<ItemMenu> itens(String perfil) {
        List<ItemMenu> menu = new ArrayList<>();
        menu.add(new ItemMenu("painel", "Visão geral", "/painel", "home"));
        if ("IMIGRANTE".equals(perfil)) {
            menu.add(new ItemMenu("trilha", "Minha trilha", "/minha-trilha", "book"));
            menu.add(new ItemMenu("aulas", "Aulas presenciais", "/aulas-presenciais", "calendar"));
            menu.add(new ItemMenu("conquistas", "Minhas conquistas", "/conquistas", "award"));
            menu.add(new ItemMenu("mensagens", "Mensagens", "/mensagens", "chat"));
            menu.add(new ItemMenu("feedback", "Meu feedback", "/feedback", "star"));
        } else if (PermissaoUsuario.ehProfessor(perfil)) {
            menu.add(new ItemMenu("revisao", "Meu conteúdo e revisões", "/revisao", "book"));
            menu.add(new ItemMenu("aulas", "Aulas presenciais", "/aulas-presenciais", "calendar"));
            menu.add(new ItemMenu("mensagens", "Mensagens", "/mensagens", "chat"));
            menu.add(new ItemMenu("feedback", "Feedbacks recebidos", "/feedback", "star"));
        } else if ("ADMINISTRADOR".equals(perfil)) {
            menu.add(new ItemMenu("aulas", "Aulas presenciais", "/aulas-presenciais", "calendar"));
        }
        if (!"IMIGRANTE".equals(perfil)) {
            menu.add(new ItemMenu("gestao", "Gestão", "/gestao", "grid"));
        }
        menu.add(new ItemMenu("perfil", "Meu perfil", "/perfil", "user"));
        return menu;
    }
}
