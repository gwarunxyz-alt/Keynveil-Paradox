package kp.game.entity.enemy;

import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.math.Rectangle;

import kp.game.entity.Player;

public interface Enemy {

    void update(float delta, Player player);
    void triggerHitEffect();
    void render(SpriteBatch batch);

    Rectangle getBounds();

    EnemyStats getStats();

    void dispose();
}
