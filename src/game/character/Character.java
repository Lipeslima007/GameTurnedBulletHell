package game.character;
/**
 *
 * @author Lipes
 */
public class Character extends Entity{
    private int hp;
    private int maxHp;
    private HurtBoxs hurtbox;

    public Character(int startX, int startY, int maxHp) {
        this.x = startX;
        this.y = startY;
        this.maxHp = maxHp;
        this.hp = maxHp;
        this.hurtbox = new HurtBoxs(x, y, 40, 40); // Tamanho igual ao sprite da nave
    }

    public void atualizarPosicao(int novoX, int novoY) {
        this.x = novoX;
        this.y = novoY;
        this.hurtbox.updatePosition(novoX, novoY);
    }
    
    public void tomarDano(int dano) {
        if (this.hp > 0) {
            this.hp -= dano;
            if (this.hp < 0) {
                this.hp = 0;
            }
        }
    }
    
    public int getHp() {
        return hp;
    }

    public int getMaxHp() {
        return maxHp;
    }

    public HurtBoxs getHurtbox() {
        return hurtbox;
    }

    /** Reinicia o personagem para a posição e HP iniciais (usado no replay). */
    public void reset(int startX, int startY) {
        this.x = startX;
        this.y = startY;
        this.hp = maxHp;
        this.hurtbox.updatePosition(startX, startY);
    }

}
