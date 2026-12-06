package GUI;


import GUI.ManagerJFrame;


public class ManagerMain {
    public static void main(String[] args) throws Exception {
//        FileHandling.readFile("staff.txt");
        java.awt.EventQueue.invokeLater(() -> new ManagerJFrame().setVisible(true));
        
    }
}