package kp.game.ui;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.math.Matrix4;

public class EnemyHealthBar {

    private final ShapeRenderer shapeRenderer;


    public EnemyHealthBar() {
        shapeRenderer = new ShapeRenderer();
    }


    public void render(
        Matrix4 projection,
        float x,
        float y,
        float width,
        float health,
        float maxHealth
    ) {

        if (health <= 0f) {
            return;
        }

        // FORCE POSITION OFFSET
        x -= 0f;     // negative = left, positive = right
        y += 12f;    // increase this to move bar UP

        float height = 2f;

        // rest of your code...
        
        float percent =
            health / maxHealth;

        percent =
            Math.max(
                0f,
                Math.min(1f, percent)
            );


        shapeRenderer.setProjectionMatrix(
            projection
        );


        shapeRenderer.begin(
            ShapeRenderer.ShapeType.Filled
        );


        // BLACK BORDER
        shapeRenderer.setColor(
            Color.BLACK
        );

        shapeRenderer.rect(
            x - 1f,
            y - 1f,
            width + 2f,
            height + 2f
        );


        // EMPTY BACKGROUND
        shapeRenderer.setColor(0.15f, 0.15f, 0.15f, 1f);

        shapeRenderer.rect(x, y, width, height);

        // CURRENT HEALTH
        shapeRenderer.setColor(Color.RED);

        shapeRenderer.rect(x, y, width * percent, height);

        shapeRenderer.end();
    }


    public void dispose() {shapeRenderer.dispose();}
}
