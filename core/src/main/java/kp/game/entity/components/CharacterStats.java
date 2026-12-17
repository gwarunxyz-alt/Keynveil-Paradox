package kp.game.entity.components;

public class CharacterStats {

    // =========================
    // LEVEL / EXPERIENCE
    // =========================

    private int level = 1;
    private int experience = 0;
    private int experienceToNextLevel = 100;


    // =========================
    // HEALTH / MANA
    // =========================

    private float maxHealth = 100f;
    private float health = maxHealth;

    private float maxMana = 50f;
    private float mana = maxMana;


    // =========================
    // BASIC STATS
    // =========================

    private float attack = 10f;
    private float defense = 5f;
    private float speed = 100f;

    private float criticalChance = 5f;


    // =========================
    // GETTERS
    // =========================

    public int getLevel() {
        return level;
    }

    public int getExperience() {
        return experience;
    }

    public int getExperienceToNextLevel() {
        return experienceToNextLevel;
    }

    public float getHealth() {
        return health;
    }

    public float getMaxHealth() {
        return maxHealth;
    }

    
    public float getMana() {
        return mana;
    }

    public float getMaxMana() {
        return maxMana;
    }

    public float getAttack() {
        return attack;
    }

    public float getDefense() {
        return defense;
    }

    public float getSpeed() {
        return speed;
    }

    public float getCriticalChance() {
        return criticalChance;
    }


    // =========================
    // HEALTH
    // =========================

    public void takeDamage(float damage) {

        float finalDamage = Math.max(1f, damage - defense);

        health -= finalDamage;

        if (health < 0) {
            health = 0;
        }
    }

    public void heal(float amount) {

        health += amount;

        if (health > maxHealth) {
            health = maxHealth;
        }
    }


    // =========================
    // MANA
    // =========================

    public boolean useMana(float amount) {

        if (mana < amount) {
            return false;
        }

        mana -= amount;
        return true;
    }

    public void restoreMana(float amount) {

        mana += amount;

        if (mana > maxMana) {
            mana = maxMana;
        }
    }


    // =========================
    // EXPERIENCE
    // =========================

    public void addExperience(int amount) {

        experience += amount;

        while (experience >= experienceToNextLevel) {

            experience -= experienceToNextLevel;

            levelUp();
        }
    }


    // =========================
    // LEVEL UP
    // =========================

    private void levelUp() {

        level++;

        experienceToNextLevel =
            (int)(experienceToNextLevel * 1.25f);

        maxHealth += 20f;
        maxMana += 10f;

        attack += 3f;
        defense += 2f;
        speed += 2f;

        health = maxHealth;
        mana = maxMana;
    }


    // =========================
    // SETTERS
    // =========================

    public void setHealth(float health) {

        this.health = Math.max(
            0,
            Math.min(health, maxHealth)
        );
    }

    public void setMana(float mana) {

        this.mana = Math.max(
            0,
            Math.min(mana, maxMana)
        );
    }
}
