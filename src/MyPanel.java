import javax.imageio.ImageIO;
import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.awt.image.BufferedImage;
import java.awt.image.ConvolveOp;
import java.awt.image.Kernel;
import java.io.File;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.security.cert.PolicyNode;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Random;

public class MyPanel extends JPanel implements ActionListener, KeyListener ,MouseListener {

    int panelS = 400;
    int PANEL_WIDTH = panelS*2;
    int PANEL_HEIGHT = panelS;
    Timer timer;
    Random rand = new Random();
    boolean W,A,S,D;
    ArrayList<Line> lines;
    int lnamt = 3;
    Vector pos = new Vector(0,0);
    Vector normalview = new Vector(0,100);
    Vector intersection;
    double distance;


    MyPanel() throws IOException {
        lines = new ArrayList<>();
        for(int i = 0; i < lnamt;i++){
            Line line = new Line((rand.nextDouble()*2-1)*100,(rand.nextDouble()*2-1)*100,(rand.nextDouble()*2-1)*100,(rand.nextDouble()*2-1)*100);
            lines.addFirst(line);
        }
        this.setPreferredSize(new Dimension(PANEL_WIDTH, PANEL_HEIGHT));
        this.setBackground(Color.BLACK);
        this.setFocusable(true);
        this.addKeyListener(this);
        this.addMouseListener(this);
        timer = new Timer(1, this);
        timer.start();
    }

    public void paint(Graphics g) {
        super.paint(g);
        Graphics2D g2d = (Graphics2D) g;
        g2d.setStroke(new BasicStroke(2));
        g2d.setColor(Color.white);
        g2d.translate(getWidth()/4, getHeight() / 2);
        for(int i = 0; i < lines.size();i++){
            int x1 = (int) lines.get(i).a.x;
            int y1 = (int) lines.get(i).a.y;
            int x2 = (int) lines.get(i).b.x;
            int y2 = (int) lines.get(i).b.y;
            g2d.drawLine(x1,y1,x2,y2);
        }
        g2d.drawOval((int)pos.x-5,(int)pos.y-5,10,10);
        g2d.setColor(Color.red);
        g2d.drawLine((int)pos.x,(int)pos.y,(int)(pos.x+normalview.x),(int)(pos.y+normalview.y));
        g2d.setColor(Color.blue);
        g2d.fillOval((int) (intersection.x-4), (int) (intersection.y-4),8,8);

        g2d.translate(getWidth()/2,0);
        g2d.setStroke(new BasicStroke(100));
        g2d.setColor(new Color((int) (100-distance), (int) (100-distance), (int) (100-distance)));
        g2d.drawLine(0,-200,0,200);


    }



    @Override
    public void actionPerformed(ActionEvent e) {
        repaint();
        if(W){
            pos = pos.add(normalview.multiply(.01));
        }
        if(S){
            pos = pos.subtract(normalview.multiply(.01));
        }
        if(D){
            normalview = normalview.rotate(.1);
        }
        if(A){
            normalview = normalview.rotate(-.1);
        }

        distance = normalview.length();
        intersection = new Vector(pos.x+normalview.x,pos.y+normalview.y);

        for(int i = 0; i < lines.size();i++){
            double x1 = lines.get(i).a.x;
            double y1 = lines.get(i).a.y;
            double x2 = lines.get(i).b.x;
            double y2 = lines.get(i).b.y;
            double x3 = pos.x;
            double y3 = pos.y;
            double x4 = pos.x+normalview.x;
            double y4 = pos.y+normalview.y;
            double denom = (x1 - x2) * (y3 - y4) - (y1 - y2) * (x3 - x4);
            if(denom == 0 )
                break;
            double px = ((x1 * y2 - y1 * x2) * (x3 - x4) - (x1 - x2) * (x3 * y4 - y3 * x4)) / denom;
            double py = ((x1 * y2 - y1 * x2) * (y3 - y4) - (y1 - y2) * (x3 * y4 - y3 * x4)) / denom;

            double tempdist = Math.sqrt(Math.pow(x3 - px,2)+Math.pow(y3 - py,2));
            if(tempdist < distance){
                distance = tempdist;
                intersection = new Vector(px,py);
                System.out.println(tempdist);
            }
        }


        PANEL_WIDTH = super.getWidth();
        PANEL_HEIGHT = super.getHeight();

    }

    @Override
    public void keyTyped(KeyEvent e) {

    }

    @Override
    public void keyPressed(KeyEvent e) {
        switch(e.getKeyCode())
        {
            case 87: W = true;
                break;
            case 65: A = true;
                break;
            case 83: S = true;
                break;
            case 68: D = true;
                break;
        }
        //System.out.println(e.getKeyCode());
    }

    @Override
    public void keyReleased(KeyEvent e) {
        switch(e.getKeyCode())
        {
            case 87: W = false;
                break;
            case 65: A = false;
                break;
            case 83: S = false;
                break;
            case 68: D = false;
                break;
        }
    }

    @Override
    public void mouseClicked(MouseEvent e) {

    }

    @Override
    public void mousePressed(MouseEvent e) {
    }

    @Override
    public void mouseReleased(MouseEvent e) {
    }

    @Override
    public void mouseEntered(MouseEvent e) {

    }

    @Override
    public void mouseExited(MouseEvent e) {

    }
}