import javax.swing.*;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.File;
import javax.imageio.ImageIO;

public class ImageFilterApp extends JFrame {

    private JLabel imageLabel;
    private BufferedImage originalImage, processedImage;
    private JComboBox<String> filterCombo;
    private JSlider intensitySlider;
    private JLabel intensityLabel;

    public ImageFilterApp() {
        setTitle("Manipulação de Imagens - Filtros com Intensidade");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(950, 650);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(10, 10));
        getContentPane().setBackground(new Color(245, 245, 245));

        // Painel superior (botões e slider)
        JPanel topPanel = new JPanel();
        topPanel.setBackground(new Color(235, 235, 235));
        topPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JButton selectButton = new JButton("Selecionar Imagem");
        JButton applyButton = new JButton("Aplicar Filtro");
        JButton resetButton = new JButton("Remover Filtro");
        JButton saveButton = new JButton("Salvar Imagem");

        String[] filters = {"Cinza", "Blur", "Sobel", "Unsharp", "Sharpening"};
        filterCombo = new JComboBox<>(filters);

        // Slider de intensidade
        intensitySlider = new JSlider(1, 10, 5);
        intensitySlider.setMajorTickSpacing(1);
        intensitySlider.setPaintTicks(true);
        intensitySlider.setPaintLabels(true);
        intensitySlider.setPreferredSize(new Dimension(200, 45));
        intensityLabel = new JLabel("Intensidade: 5");

        intensitySlider.addChangeListener(e -> {
            intensityLabel.setText("Intensidade: " + intensitySlider.getValue());
        });

        topPanel.add(selectButton);
        topPanel.add(filterCombo);
        topPanel.add(intensityLabel);
        topPanel.add(intensitySlider);
        topPanel.add(applyButton);
        topPanel.add(resetButton);
        topPanel.add(saveButton);

        add(topPanel, BorderLayout.NORTH);

        // Área central da imagem
        imageLabel = new JLabel("", JLabel.CENTER);
        imageLabel.setBackground(Color.WHITE);
        imageLabel.setOpaque(true);
        add(imageLabel, BorderLayout.CENTER);

        // Ações dos botões
        selectButton.addActionListener(e -> selectImage());
        applyButton.addActionListener(e -> applyFilter());
        resetButton.addActionListener(e -> resetImage());
        saveButton.addActionListener(e -> saveImage());
    }

    private void selectImage() {
        JFileChooser chooser = new JFileChooser();
        chooser.setFileFilter(new javax.swing.filechooser.FileNameExtensionFilter("Imagens JPG", "jpg", "jpeg"));
        int result = chooser.showOpenDialog(this);

        if (result == JFileChooser.APPROVE_OPTION) {
            try {
                File file = chooser.getSelectedFile();
                originalImage = ImageIO.read(file);
                processedImage = null;
                updateImageLabel(originalImage);
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Erro ao carregar imagem: " + ex.getMessage());
            }
        }
    }

    private void applyFilter() {
        if (originalImage == null) {
            JOptionPane.showMessageDialog(this, "Selecione uma imagem primeiro!");
            return;
        }

        int intensity = intensitySlider.getValue();
        String selected = (String) filterCombo.getSelectedItem();

        switch (selected) {
            case "Cinza":
                processedImage = Filters.toGray(originalImage, intensity);
                break;
            case "Blur":
                processedImage = Filters.blur(originalImage, intensity);
                break;
            case "Sobel":
                processedImage = Filters.sobel(originalImage, intensity);
                break;
            case "Unsharp":
                processedImage = Filters.unsharp(originalImage, intensity);
                break;
            case "Sharpening":
                processedImage = Filters.sharpen(originalImage, intensity);
                break;
        }

        updateImageLabel(processedImage);
    }

    private void resetImage() {
        if (originalImage != null) {
            processedImage = null;
            updateImageLabel(originalImage);
        }
    }

    private void saveImage() {
        if (processedImage == null) {
            JOptionPane.showMessageDialog(this, "Nenhuma imagem processada para salvar!");
            return;
        }

        JFileChooser chooser = new JFileChooser();
        chooser.setDialogTitle("Salvar imagem como...");
        chooser.setFileFilter(new javax.swing.filechooser.FileNameExtensionFilter("Imagens JPG", "jpg"));

        if (chooser.showSaveDialog(this) == JFileChooser.APPROVE_OPTION) {
            try {
                File outputFile = new File(chooser.getSelectedFile() + ".jpg");
                ImageIO.write(processedImage, "jpg", outputFile);
                JOptionPane.showMessageDialog(this, "Imagem salva com sucesso!");
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Erro ao salvar imagem: " + ex.getMessage());
            }
        }
    }

    private void updateImageLabel(BufferedImage img) {
        if (img != null) {
            Image scaled = img.getScaledInstance(imageLabel.getWidth(), imageLabel.getHeight(), Image.SCALE_SMOOTH);
            imageLabel.setIcon(new ImageIcon(scaled));
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new ImageFilterApp().setVisible(true));
    }
}
