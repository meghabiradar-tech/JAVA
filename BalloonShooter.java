import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.util.ArrayList;
import java.util.Random;

public class BalloonShooter extends JPanel
        implements KeyListener, ActionListener {

    int gunX = 235, gunY = 350, gunDX = 0;

    ArrayList<Rectangle> balloons = new ArrayList<>();
    ArrayList<Integer> speed = new ArrayList<>();
    ArrayList<Color> colors = new ArrayList<>();
    ArrayList<Rectangle> bullets = new ArrayList<>();

    Timer timer;
    Random rand = new Random();

    int score = 0;
    int health = 20;
    int level = 1;

    boolean machineGun = false; // B cheat

    public BalloonShooter() {
        setPreferredSize(new Dimension(500, 400));
        setBackground(Color.BLACK);

        for (int i = 0; i < 5; i++) {
            balloons.add(new Rectangle(rand.nextInt(450), 400, 30, 30));
            speed.add(2);
            colors.add(randomColor());
        }

        timer = new Timer(30, this);
        timer.start();

        setFocusable(true);
        addKeyListener(this);
    }

    Color randomColor() {
        return new Color(rand.nextInt(256),
                rand.nextInt(256),
                rand.nextInt(256));
    }

    void updateLevel() {
        if (score >= 10)
            level = 3;
        else if (score >= 5)
            level = 2;
        else
            level = 1;

        for (int i = 0; i < speed.size(); i++)
            speed.set(i, level + 1);
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);

        // Gun
        g.setColor(Color.GRAY);
        g.fillRect(gunX + 8, gunY - 25, 4, 25);
        g.fillRect(gunX, gunY, 20, 10);

        // Balloons
        for (int i = 0; i < balloons.size(); i++) {
            g.setColor(colors.get(i));
            Rectangle b = balloons.get(i);
            g.fillOval(b.x, b.y, b.width, b.height);
        }

        // Bullets
        g.setColor(Color.YELLOW);
        for (Rectangle r : bullets)
            g.fillRect(r.x, r.y, r.width, r.height);

        // UI
        g.setColor(Color.WHITE);
        g.drawString("Score: " + score, 10, 20);
        g.drawString("Level: " + level, 10, 40);
        g.drawString("Health", 10, 60);

        g.setColor(Color.RED);
        g.drawRect(70, 50, 200, 10);
        g.fillRect(70, 50, health * 10, 10);

        if (machineGun)
            g.drawString("MACHINE GUN", 360, 20);
    }

    @Override
    public void actionPerformed(ActionEvent e) {

        gunX += gunDX;
        if (gunX < 0)
            gunX = 0;
        if (gunX > 480)
            gunX = 480;

        updateLevel();

        // Machine gun cheat
        if (machineGun) {
            bullets.add(new Rectangle(gunX + 9, gunY - 25, 2, 8));
        }

        // Balloons movement
        for (int i = 0; i < balloons.size(); i++) {
            Rectangle b = balloons.get(i);
            b.y -= speed.get(i);

            if (b.y < 0) {
                health--;

                b.y = 400;
                b.x = rand.nextInt(450);
                colors.set(i, randomColor());

                if (health <= 0) {
                    JOptionPane.showMessageDialog(this,
                            "Game Over\nScore: " + score);
                    System.exit(0);
                }
            }
        }

        // Bullets movement
        for (int i = 0; i < bullets.size(); i++) {
            bullets.get(i).y -= 6;
            if (bullets.get(i).y < 0) {
                bullets.remove(i);
                i--;
            }
        }

        // Collision detection
        for (int i = 0; i < bullets.size(); i++) {
            for (int j = 0; j < balloons.size(); j++) {
                if (bullets.get(i).intersects(balloons.get(j))) {
                    score++;

                    balloons.get(j).y = 400;
                    balloons.get(j).x = rand.nextInt(450);
                    colors.set(j, randomColor());

                    bullets.remove(i);
                    i--;
                    break;
                }
            }
        }

        repaint();
    }

    @Override
    public void keyPressed(KeyEvent e) {
        int k = e.getKeyCode();

        if (k == KeyEvent.VK_LEFT)
            gunDX = -6;
        if (k == KeyEvent.VK_RIGHT)
            gunDX = 6;

        if (k == KeyEvent.VK_SPACE)
            bullets.add(new Rectangle(gunX + 9, gunY - 25, 2, 8));

        // ONLY TWO CHEAT CODES
        if (k == KeyEvent.VK_H)
            health = 20; // Full health

        if (k == KeyEvent.VK_B)
            machineGun = !machineGun; // Toggle machine gun
    }

    @Override
    public void keyReleased(KeyEvent e) {
        gunDX = 0;
    }

    @Override
    public void keyTyped(KeyEvent e) {
    }

    public static void main(String[] args) {
        JFrame f = new JFrame("Balloon Shooter");
        f.add(new BalloonShooter());
        f.pack();
        f.setLocationRelativeTo(null);
        f.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        f.setVisible(true);
    }
}
