import java.awt.*;
import java.awt.event.KeyEvent;
import java.awt.event.KeyListener;
import java.util.Arrays;

public class newKeylistener implements KeyListener{
    int[] keysDown = new int[0];
    int[] keysJustPressed = new int[0];

    public void addSelf(Component component){
        component.addKeyListener(this);
    }
    public boolean keyIsDown(int keyCode){
        return arrayIncludes(keysDown, keyCode);
    }
    public boolean keyJustPressed(int keyCode){
        if (arrayIncludes(keysJustPressed, keyCode)) {
            keysJustPressed = removeFromIntArray(keysJustPressed, keyCode);
            return true;
        }
        return false;
    }
    
    @Override
    public void keyPressed(KeyEvent e) {
        int keyCode = e.getKeyCode();
        if (!arrayIncludes(keysDown, keyCode)) {
            keysJustPressed = addToIntArray(keysJustPressed, keyCode);
        }
        addToKeyCodes(keyCode);
    }

    @Override
    public void keyReleased(KeyEvent e) {
        subToKeyCodes(e.getKeyCode());
    }

    @Override
    public void keyTyped(KeyEvent e) {
        //keyDown = e.getKeyCode();
    }

    public void addToKeyCodes(int value){
        keysDown = addToIntArray(keysDown, value);
    }
    public void subToKeyCodes(int value){
        int[] newKeys = new int[1];

        for(int i = 0; i < keysDown.length; i++){
            if(keysDown[i] != value) newKeys = addToIntArray(newKeys, keysDown[i]);
        }
        keysDown = newKeys;
    }
    public int[] addToIntArray(int[] array, int value){
        int[] newArr = Arrays.copyOf(array, array.length + 1);
        newArr[array.length] = value;
        return newArr;
    }
    public int[] removeFromIntArray(int[] array, int value){
        int[] result = new int[0];
        for(int i = 0; i < array.length; i++){
            if(array[i] != value) result = addToIntArray(result, array[i]);
        }
        return result;
    }
    public boolean arrayIncludes(int[] array, int value){
        for(int i = 0; i < array.length; i++){
            if(array[i] == value) return true;
        }
        return false;
    }
}
