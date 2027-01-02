package io.github.scott2100.pacman;

import java.awt.Image;
import java.awt.Graphics;
import java.awt.Color;
import java.awt.event.*;
import java.awt.Dimension;
import javax.swing.*;

class PacManPanel extends JPanel implements KeyListener {

	public static int tileSize = 20;
	static Maze pacMaze = Maze.mazeFromFile();
	public static int height = pacMaze.height() * tileSize;
	public static int width = pacMaze.width() * tileSize;

	PacMan pacMan = new PacMan(tileSize, tileSize, tileSize, 3, pacMaze);
	Timer timer;

	public PacManPanel() {
		this.setPreferredSize(new Dimension(width, height));
		this.setFocusable(true);
		setDoubleBuffered(true);
		addKeyListener(this);
		this.timer = new Timer(16, new ActionListener() {
			@Override
			public void actionPerformed(ActionEvent e) {
				tick();
			}
		});
	}

	public void tick() {
		assert SwingUtilities.isEventDispatchThread();
		pacMan.move();
		repaint();
	}

	public void start(){
		this.timer.start();
	}

	protected void paintComponent(Graphics g) {
		Image image = createImage(width, height);
		Graphics g2 = image.getGraphics();

		g2.setColor(Color.BLACK);
		g2.fillRect(0, 0, width, height);

		for (int row = 0; row < pacMaze.height(); row++) {
			for (int col = 0; col < pacMaze.width(); col++) {

				g2.setColor(Color.BLUE);

				if (pacMaze.isWall(row, col)) {

					if(!pacMaze.isWall(row-1, col)){
						g2.drawLine(col * pacMan.getSize(), row * pacMan.getSize(), (col+1) * pacMan.getSize(), row * pacMan.getSize());
					}

					if(!pacMaze.isWall(row+1, col)){
						g2.drawLine(col * pacMan.getSize(), (row + 1) * pacMan.getSize(), (col+1) * pacMan.getSize(), (row + 1) * pacMan.getSize());
					}

					if(!pacMaze.isWall(row, col-1)){
						g2.drawLine(col * pacMan.getSize(), row * pacMan.getSize(), col * pacMan.getSize(), (row + 1) * pacMan.getSize());
					}

					if(!pacMaze.isWall(row, col+1)){
						g2.drawLine((col + 1) * pacMan.getSize(), row * pacMan.getSize(), (col + 1) * pacMan.getSize(), (row + 1) * pacMan.getSize());
					}
				}
				if (pacMaze.isGhostDoor(row, col)) {
					g2.setColor(Color.PINK);
					g2.drawLine(col * pacMan.getSize(), row * pacMan.getSize(), (col + 1) * pacMan.getSize(), row* pacMan.getSize());
				}
				if (pacMaze.isDot(row, col)) {
					g2.setColor(Color.ORANGE);
					g2.fillOval(((col * pacMan.getSize()) + 7), ((row * pacMan.getSize()) + 7), 5, 5);
				}
				if (pacMaze.isEnergizer(row, col)) {
					g2.setColor(Color.ORANGE);
					g2.fillOval(((col * pacMan.getSize()) + 4), ((row * pacMan.getSize()) + 4), 10, 10);
				}
			}
		}


		g2.setColor(Color.YELLOW);
		g2.fillRect(pacMan.getPacManX(), pacMan.getPacManY(), pacMan.getSize(), pacMan.getSize());
		g2.dispose();
		g.drawImage(image, 0, 0, null);
	}

	@Override
	public void keyPressed(KeyEvent e) {
		int key = e.getKeyCode();

		if (key == KeyEvent.VK_LEFT) {
			pacMan.setQueuedDirection(Direction.LEFT);
		}

		if (key == KeyEvent.VK_RIGHT) {
			pacMan.setQueuedDirection(Direction.RIGHT);
		}

		if (key == KeyEvent.VK_UP) {
			pacMan.setQueuedDirection(Direction.UP);
		}

		if (key == KeyEvent.VK_DOWN) {
			pacMan.setQueuedDirection(Direction.DOWN);
		}
	}

	@Override
	public void keyReleased(KeyEvent e) {
		//
	}

	@Override
	public void keyTyped(KeyEvent e) {
		//
	}

}
