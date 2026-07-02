package game.character;

public class HurtBoxsController {
    
    public static boolean verificarColisao(HurtBoxs alvo, HurtBoxs projetil) {
        if (alvo == null || projetil == null) {
            return false;
        }
        return alvo.colidiuEm(projetil);
    }
}
