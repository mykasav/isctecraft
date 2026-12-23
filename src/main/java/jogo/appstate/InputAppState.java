package jogo.appstate;

import com.jme3.app.Application;
import com.jme3.app.state.BaseAppState;
import com.jme3.input.KeyInput;
import com.jme3.input.MouseInput;
import com.jme3.input.controls.ActionListener;
import com.jme3.input.controls.AnalogListener;
import com.jme3.input.controls.KeyTrigger;
import com.jme3.input.controls.MouseAxisTrigger;
import com.jme3.input.controls.MouseButtonTrigger;
import com.jme3.math.Vector2f;
import com.jme3.math.Vector3f;

public class InputAppState extends BaseAppState implements ActionListener, AnalogListener {

    private boolean forward, backward, left, right;
    private boolean sprint;
    private volatile boolean jumpRequested;
    private volatile boolean breakRequested;
    private volatile boolean attackRequested;
    private volatile boolean toggleShadingRequested;
    private volatile boolean respawnRequested;
    private volatile boolean interactRequested;
    private volatile boolean skipDayRequested;
    private volatile boolean saveRequested;
    private volatile boolean loadRequested;
    private volatile boolean nextRecipeRequested;
    private volatile boolean nextOfferRequested;
    private volatile boolean confirmRequested;
    private volatile boolean nextBlockRequested;
    private volatile boolean drinkPotionRequested;
    private float mouseDX, mouseDY;
    private boolean mouseCaptured = true;

    @Override
    protected void initialize(Application app) {
        var im = app.getInputManager();
        im.addMapping("MoveForward", new KeyTrigger(KeyInput.KEY_W));
        im.addMapping("MoveBackward", new KeyTrigger(KeyInput.KEY_S));
        im.addMapping("MoveLeft", new KeyTrigger(KeyInput.KEY_A));
        im.addMapping("MoveRight", new KeyTrigger(KeyInput.KEY_D));
        im.addMapping("Jump", new KeyTrigger(KeyInput.KEY_SPACE));
        im.addMapping("Sprint", new KeyTrigger(KeyInput.KEY_LSHIFT));
        im.addMapping("MouseX+", new MouseAxisTrigger(MouseInput.AXIS_X, false));
        im.addMapping("MouseX-", new MouseAxisTrigger(MouseInput.AXIS_X, true));
        im.addMapping("MouseY+", new MouseAxisTrigger(MouseInput.AXIS_Y, false));
        im.addMapping("MouseY-", new MouseAxisTrigger(MouseInput.AXIS_Y, true));
        im.addMapping("ToggleMouse", new KeyTrigger(KeyInput.KEY_TAB));
        // Break voxel or attack (left mouse): CombateAppState decides which one
        im.addMapping("Break", new MouseButtonTrigger(com.jme3.input.MouseInput.BUTTON_LEFT));
        im.addMapping("ToggleShading", new KeyTrigger(KeyInput.KEY_L));
        im.addMapping("Respawn", new KeyTrigger(KeyInput.KEY_R));
        im.addMapping("Interact", new KeyTrigger(KeyInput.KEY_E));
        im.addMapping("SkipDay", new KeyTrigger(KeyInput.KEY_N));
        im.addMapping("SaveGame", new KeyTrigger(KeyInput.KEY_K));
        im.addMapping("LoadGame", new KeyTrigger(KeyInput.KEY_P));
        // Crafting e loja (jogo): C = receita seguinte, B = artigo seguinte, F = confirmar
        im.addMapping("NextRecipe", new KeyTrigger(KeyInput.KEY_C));
        im.addMapping("NextOffer", new KeyTrigger(KeyInput.KEY_B));
        im.addMapping("Confirm", new KeyTrigger(KeyInput.KEY_F));
        im.addMapping("NextBlock", new KeyTrigger(KeyInput.KEY_Q));
        im.addMapping("DrinkPotion", new KeyTrigger(KeyInput.KEY_H));

        im.addListener(this, "MoveForward", "MoveBackward", "MoveLeft", "MoveRight", "Jump", "Sprint", "ToggleMouse", "Break", "ToggleShading", "Respawn", "Interact", "SkipDay", "SaveGame", "LoadGame", "NextRecipe", "NextOffer", "Confirm", "NextBlock", "DrinkPotion");
        im.addListener(this, "MouseX+", "MouseX-", "MouseY+", "MouseY-");
    }

    @Override
    protected void cleanup(Application app) {
        var im = app.getInputManager();
        im.deleteMapping("MoveForward");
        im.deleteMapping("MoveBackward");
        im.deleteMapping("MoveLeft");
        im.deleteMapping("MoveRight");
        im.deleteMapping("Jump");
        im.deleteMapping("Sprint");
        im.deleteMapping("MouseX+");
        im.deleteMapping("MouseX-");
        im.deleteMapping("MouseY+");
        im.deleteMapping("MouseY-");
        im.deleteMapping("ToggleMouse");
        im.deleteMapping("Break");
        im.deleteMapping("ToggleShading");
        im.deleteMapping("Respawn");
        im.deleteMapping("Interact");
        im.deleteMapping("SkipDay");
        im.deleteMapping("SaveGame");
        im.deleteMapping("LoadGame");
        im.deleteMapping("DrinkPotion");
        im.removeListener(this);
    }

    @Override
    protected void onEnable() {
        setMouseCaptured(true);
    }

    @Override
    protected void onDisable() { }

    @Override
    public void onAction(String name, boolean isPressed, float tpf) {
        if (isPressed) {
            System.out.println("Input received: " + name + " (mouse captured: " + mouseCaptured + ")");
        }
        switch (name) {
            case "MoveForward" -> forward = isPressed;
            case "MoveBackward" -> backward = isPressed;
            case "MoveLeft" -> left = isPressed;
            case "MoveRight" -> right = isPressed;
            case "Sprint" -> sprint = isPressed;
            case "Jump" -> {
                if (isPressed) jumpRequested = true;
            }
            case "ToggleMouse" -> {
                if (isPressed) setMouseCaptured(!mouseCaptured);
            }
            case "Break" -> {
                if (isPressed && mouseCaptured) {
                    breakRequested = true;
                    attackRequested = true;
                }
            }
            case "ToggleShading" -> {
                if (isPressed) toggleShadingRequested = true;
            }
            case "Respawn" -> {
                if (isPressed) respawnRequested = true;
            }
            case "Interact" -> {
                if (isPressed && mouseCaptured) interactRequested = true;
            }
            case "SkipDay" -> {
                if (isPressed) skipDayRequested = true;
            }
            case "SaveGame" -> {
                if (isPressed) saveRequested = true;
            }
            case "LoadGame" -> {
                if (isPressed) loadRequested = true;
            }
            case "NextRecipe" -> {
                if (isPressed) nextRecipeRequested = true;
            }
            case "NextBlock" -> {
                if (isPressed) nextBlockRequested = true;
            }
            case "DrinkPotion" -> {
                if (isPressed) drinkPotionRequested = true;
            }
            case "NextOffer" -> {
                if (isPressed) nextOfferRequested = true;
            }
            case "Confirm" -> {
                if (isPressed) confirmRequested = true;
            }
        }
    }

    @Override
    public void onAnalog(String name, float value, float tpf) {
        if (!mouseCaptured) return;
        switch (name) {
            case "MouseX+" -> mouseDX += value;
            case "MouseX-" -> mouseDX -= value;
            case "MouseY+" -> mouseDY += value;
            case "MouseY-" -> mouseDY -= value;
        }
    }

    public Vector3f getMovementXZ() {
        float fb = (forward ? 1f : 0f) + (backward ? -1f : 0f);
        float lr = (right ? 1f : 0f) + (left ? -1f : 0f);
        return new Vector3f(lr, 0f, -fb);
    }

    public boolean isSprinting() {
        return sprint;
    }

    public boolean consumeJumpRequested() {
        boolean jr = jumpRequested;
        jumpRequested = false;
        return jr;
    }

    public boolean consumeBreakRequested() {
        boolean r = breakRequested;
        breakRequested = false;
        return r;
    }

    /**
     * Same click as {@link #consumeBreakRequested()}: if there is an enemy under the
     * crosshair the click is an attack, otherwise it breaks a block.
     */
    public boolean consumeAttackRequested() {
        boolean r = attackRequested;
        attackRequested = false;
        return r;
    }

    public boolean consumeToggleShadingRequested() {
        boolean r = toggleShadingRequested;
        toggleShadingRequested = false;
        return r;
    }

    public boolean consumeRespawnRequested() {
        boolean r = respawnRequested;
        respawnRequested = false;
        return r;
    }

    public boolean consumeInteractRequested() {
        boolean r = interactRequested;
        interactRequested = false;
        return r;
    }

    public boolean consumeSkipDayRequested() {
        boolean r = skipDayRequested;
        skipDayRequested = false;
        return r;
    }

    public boolean consumeSaveRequested() {
        boolean r = saveRequested;
        saveRequested = false;
        return r;
    }

    public boolean consumeLoadRequested() {
        boolean r = loadRequested;
        loadRequested = false;
        return r;
    }

    /** @return true (uma vez) se a tecla C foi carregada: escolher a receita seguinte */
    public boolean consumeNextRecipeRequested() {
        boolean r = nextRecipeRequested;
        nextRecipeRequested = false;
        return r;
    }

    /** @return true (uma vez) se a tecla B foi carregada: escolher o artigo seguinte da loja */
    public boolean consumeNextOfferRequested() {
        boolean r = nextOfferRequested;
        nextOfferRequested = false;
        return r;
    }

    /** @return true (uma vez) se a tecla F foi carregada: fabricar ou comprar o que está escolhido */
    public boolean consumeConfirmRequested() {
        boolean r = confirmRequested;
        confirmRequested = false;
        return r;
    }

    /** @return true (uma vez) se a tecla Q foi carregada: escolher o bloco seguinte a colocar */
    public boolean consumeNextBlockRequested() {
        boolean r = nextBlockRequested;
        nextBlockRequested = false;
        return r;
    }

    /** @return true (uma vez) se a tecla H foi carregada: beber uma poção de vida */
    public boolean consumeDrinkPotionRequested() {
        boolean r = drinkPotionRequested;
        drinkPotionRequested = false;
        return r;
    }

    public Vector2f consumeMouseDelta() {
        Vector2f d = new Vector2f(mouseDX, mouseDY);
        mouseDX = 0f;
        mouseDY = 0f;
        return d;
    }

    public void setMouseCaptured(boolean captured) {
        this.mouseCaptured = captured;
        var im = getApplication().getInputManager();
        im.setCursorVisible(!captured);
        mouseDX = 0f;
        mouseDY = 0f;
    }

    public boolean isMouseCaptured() {
        return mouseCaptured;
    }
}