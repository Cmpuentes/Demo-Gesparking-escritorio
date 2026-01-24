/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Diseños;

import com.formdev.flatlaf.FlatLightLaf;
import javax.swing.UIManager;
import javax.swing.UnsupportedLookAndFeelException;

/**
 *
 * @author JEFE CIBERSEGURIDA
 */
public class Main {
     public static void main(String[] args) {

         // 🔥 APLICAR LOOK AND FEEL PRIMERO
        try {
            UIManager.setLookAndFeel(new FlatLightLaf());
        } catch (UnsupportedLookAndFeelException e) {
        }

        // 🔥 LUEGO mostrar el splash
        SplashScreen splash = new SplashScreen();
        splash.setVisible(true);

      
    }
}
