package first.elemental_emerge.event.modEvent;

import com.mojang.blaze3d.platform.InputConstants;
import first.elemental_emerge.utils.Utils;
import net.minecraftforge.client.event.InputEvent;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.eventbus.api.Cancelable;
import net.minecraftforge.eventbus.api.Event;
import org.lwjgl.glfw.GLFW;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;


@Cancelable
public class MouseEvent extends Event {


    public int button;


// public static boolean Left;


// public static boolean Right;

    public int time;
    // public static boolean Middle;
    public int action;
    public int modifiers;

    public MouseEvent(int button, int action, int modifiers) {


        //  System.out.println(action);

//   if(button==0&&action==0)
        this.time = 5 + Utils.getTickCount();
        this.button = button;
        this.action = action;
        this.modifiers = modifiers;


        if (action < 2) {




            if (Mouse.MouseList.size() > 40) {
                List<Integer> orderedKeyList = new ArrayList<>(Mouse.MouseList.keySet());
                int i = orderedKeyList.get(0);
                MouseEvent keyClick1Event= Mouse.MouseList.get(i);

                keyClick1Event.action=0;

                MinecraftForge.EVENT_BUS.post(keyClick1Event);
                Mouse.MouseList.remove(i);
            }



            Mouse.MouseList.put(button, this);
        }

        //  if (action == 1) {
        //      if (button == 0) {
        //          Left = true;
        //      } else if (button == 1) {
        //          Right = true;
        //      } else if (button == 2) {
        //          Right = true;
        //      }
        //  }else {
        //      if (button == 0) {
        //          Left = false;
        //      } else if (button == 1) {
        //          Right = false;
        //      } else if (button == 2) {
        //          Right = false;
        //      }
        //  }


    }

    /**
     * {@return the mouse button's input code}
     *
     * @see GLFW mouse constants starting with 'GLFW_MOUSE_BUTTON_'
     * @see <a href="https://www.glfw.org/docs/latest/group__buttons.html" target="_top">the online GLFW documentation</a>
     */
    public int getButton() {
        return button;
    }

    /**
     * {@return the mouse button's action}
     *
     * @see InputConstants#PRESS
     * @see InputConstants#RELEASE
     */
    public int getAction() {
        return action;
    }

    /**
     * {@return a bit field representing the active modifier keys}
     *
     * @see InputConstants#MOD_CONTROL CTRL modifier key bit
     * @see GLFW#GLFW_MOD_SHIFT SHIFT modifier key bit
     * @see GLFW#GLFW_MOD_ALT ALT modifier key bit
     * @see GLFW#GLFW_MOD_SUPER SUPER modifier key bit
     * @see GLFW#GLFW_KEY_CAPS_LOCK CAPS LOCK modifier key bit
     * @see GLFW#GLFW_KEY_NUM_LOCK NUM LOCK modifier key bit
     * @see <a href="https://www.glfw.org/docs/latest/group__mods.html" target="_top">the online GLFW documentation</a>
     */
    public int getModifiers() {
        return modifiers;
    }

    public static class Mouse {

        public static HashMap<Integer, MouseEvent> MouseList = new HashMap<>();//注意 不能放静态字段在事件类内


    }


}
