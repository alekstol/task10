package org.example;

import javax.swing.*;
import javax.swing.filechooser.FileNameExtensionFilter;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.io.File;
import java.util.List;
public class FrameMain extends JFrame {
    private JTable table;
    private DefaultTableModel tableModel;
    private String currentFilePath = null;
    public FrameMain() {
        setTitle("Параллельные линии");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(600, 500);
        setLocationRelativeTo(null);
        tableModel = new DefaultTableModel(new Object[]{"a", "b", "c"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return true;
            }
        };
        table = new JTable(tableModel);
        table.setSelectionMode(ListSelectionModel.MULTIPLE_INTERVAL_SELECTION);
        JScrollPane scrollPane = new JScrollPane(table);
        JButton loadButton = new JButton("Загрузить из файла");
        JButton saveButton = new JButton("Сохранить в файл");
        JButton findButton = new JButton("Найти параллельные");
        loadButton.addActionListener(this::loadFromFile);
        saveButton.addActionListener(this::saveToFile);
        findButton.addActionListener(this::findParallelLines);
        JPanel buttonPanel = new JPanel(new FlowLayout());
        buttonPanel.add(loadButton);
        buttonPanel.add(saveButton);
        buttonPanel.add(findButton);
        setLayout(new BorderLayout());
        add(scrollPane, BorderLayout.CENTER);
        add(buttonPanel, BorderLayout.SOUTH);
    }
    private void loadFromFile(ActionEvent e) {
        JFileChooser chooser = new JFileChooser();
        chooser.setFileFilter(new FileNameExtensionFilter("Текстовые файлы (*.txt)", "txt"));
        if (chooser.showOpenDialog(this) == JFileChooser.APPROVE_OPTION) {
            File file = chooser.getSelectedFile();
            try {
                List<Line> lines = LineProcessor.readLinesFromFile(file.getAbsolutePath());
                displayLinesInTable(lines);
                currentFilePath = file.getAbsolutePath();
                JOptionPane.showMessageDialog(this, "Данные загружены успешно.");
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Ошибка при загрузке: " + ex.getMessage(), "Ошибка", JOptionPane.ERROR_MESSAGE);
                ex.printStackTrace();
            }
        }
    }
    private void saveToFile(ActionEvent e) {
        JFileChooser chooser = new JFileChooser();
        chooser.setSelectedFile(new File(currentFilePath != null ? currentFilePath : "output.txt"));
        chooser.setFileFilter(new FileNameExtensionFilter("Текстовые файлы (*.txt)", "txt"));
        if (chooser.showSaveDialog(this) == JFileChooser.APPROVE_OPTION) {
            File file = chooser.getSelectedFile();
            if (!file.getName().endsWith(".txt")) {
                file = new File(file.getAbsolutePath() + ".txt");
            }
            try {
                List<Line> lines = getLinesFromTable();
                LineProcessor.writeLinesToFile(lines, file.getAbsolutePath());
                currentFilePath = file.getAbsolutePath();
                JOptionPane.showMessageDialog(this, "Данные сохранены в " + file.getName());
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Ошибка при сохранении: " + ex.getMessage(), "Ошибка", JOptionPane.ERROR_MESSAGE);
                ex.printStackTrace();
            }
        }
    }
    private void findParallelLines(ActionEvent e) {
        try {
            List<Line> lines = getLinesFromTable();
            List<Integer> indices = LineProcessor.findMaxParallelGroup(lines);
            table.clearSelection();
            for (int idx : indices) {
                table.addRowSelectionInterval(idx, idx);
            }

            if (indices.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Нет данных.");
            } else {
                JOptionPane.showMessageDialog(this,
                        "Найдена группа из " + indices.size() + " параллельных линий.\n" +
                                "Индексы: " + indices,
                        "Результат",
                        JOptionPane.INFORMATION_MESSAGE);
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Ошибка обработки: " + ex.getMessage(), "Ошибка", JOptionPane.ERROR_MESSAGE);
            ex.printStackTrace();
        }
    }
    private void displayLinesInTable(List<Line> lines) {
        tableModel.setRowCount(0); // очистить
        for (Line line : lines) {
            tableModel.addRow(new Object[]{line.a, line.b, line.c});
        }
    }
    private List<Line> getLinesFromTable() {
        String[][] data = new String[tableModel.getRowCount()][3];
        for (int i = 0; i < tableModel.getRowCount(); i++) {
            data[i][0] = tableModel.getValueAt(i, 0).toString();
            data[i][1] = tableModel.getValueAt(i, 1).toString();
            data[i][2] = tableModel.getValueAt(i, 2).toString();
        }
        return LineProcessor.stringArrayToLines(data);
    }
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            } catch (Exception ignored) {}
            new FrameMain().setVisible(true);
        });
    }
}