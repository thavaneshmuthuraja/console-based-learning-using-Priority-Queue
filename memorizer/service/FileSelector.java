package memorizer.service;
import javax.swing.*;
import javax.swing.filechooser.FileNameExtensionFilter;
import java.io.File;

public class FileSelector {
    public String selectFile() {
        if (java.awt.GraphicsEnvironment.isHeadless()) {
            System.out.print("Enter the path to the flashcard file: ");
            java.util.Scanner scanner = new java.util.Scanner(System.in);
            String input = scanner.nextLine();
            return input != null ? input.trim() : null;
        }

        JFrame parentFrame = new JFrame();
        parentFrame.setAlwaysOnTop(true);
        parentFrame.setDefaultCloseOperation(WindowConstants.DISPOSE_ON_CLOSE);
        parentFrame.setUndecorated(true);
        parentFrame.pack();
        parentFrame.setLocationRelativeTo(null);

        JFileChooser chooser = new JFileChooser();
        chooser.setFileFilter(new FileNameExtensionFilter("Text Files", "txt"));

        int result = chooser.showOpenDialog(parentFrame);
        parentFrame.dispose();

        if (result == JFileChooser.APPROVE_OPTION) {
            File selected = chooser.getSelectedFile();
            System.out.println("[📄] File selected: " + selected.getName());
            return selected.getAbsolutePath();
        }

        System.out.println("[⚠️] File selection cancelled.");
        return null;
    }
}
