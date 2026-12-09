/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package app;

import gui.SikasFrame;
import javax.swing.SwingUtilities;
/**
 *
 * @author acka
 */
// Dibantu AI: titik masuk utama aplikasi SIKAS yang meluncurkan antarmuka Swing SikasFrame
public class Main {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            new SikasFrame().setVisible(true);
        });
    }
}