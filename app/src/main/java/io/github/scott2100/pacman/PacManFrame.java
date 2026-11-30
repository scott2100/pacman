package io.github.scott2100.pacman;

import javax.swing.*;

public class PacManFrame {
	public static void main(String[] args) {
		SwingUtilities.invokeLater(() -> {
				JFrame frame = new JFrame("Pacman");
				PacManPanel pacmanPanel = new PacManPanel();
				frame.add(pacmanPanel);
				frame.pack();
				frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
				frame.setVisible(true);
				pacmanPanel.start();
		});
	}
}
