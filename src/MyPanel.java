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
    int lnamt = 10;
    Vector pos = new Vector(0,0);
    int rayamt = 131;
    double fov = 120;
    double turnspeed = 0.05;
    double walkspeed = 0.005;
    double spacing = fov/rayamt*Math.PI/180;
    Vector[] rays = new Vector[rayamt];
    Vector[] intersection = new Vector[rayamt];
    double[] distance = new double[rayamt];


    MyPanel() throws IOException {
        lines = new ArrayList<>();
        for(int i = 0; i < lnamt;i++){
            Line line = new Line((rand.nextDouble()*2-1)*100,(rand.nextDouble()*2-1)*100,(rand.nextDouble()*2-1)*100,(rand.nextDouble()*2-1)*100);
            lines.addFirst(line);
        }
        int counter = 1;
        rays[0] = new Vector(0,100);
        for(int i = 0; i < rayamt/2;i++){
            rays[counter++] = rays[0].rotate(-spacing*(i+1));
        }
        for(int i = 0; i < rayamt/2;i++){
            rays[counter++] = rays[0].rotate(spacing*(i+1));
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
        for(int i = 0; i < rayamt;i++){
            g2d.setColor(Color.red);
            g2d.drawLine((int)pos.x,(int)pos.y,(int)(pos.x+rays[i].x),(int)(pos.y+rays[i].y));
            g2d.setColor(Color.blue);
            g2d.fillOval((int) (intersection[i].x-4), (int) (intersection[i].y-4),8,8);
        }


        g2d.translate(getWidth()/2,0);

        int linespace = 400/rayamt;
        g2d.setStroke(new BasicStroke(linespace));
        //g2d.setColor(new Color((int) (100-distance[0]), (int) (100-distance[0]), (int) (100-distance[0])));
        //g2d.drawLine(0, (int) (-200/distance[0]),0,(int) (200/distance[0]));
        //Right hand rays
        for(int i = 0; i <= rayamt/2;i++){
            g2d.setColor(new Color((int) (100-distance[i]), (int) (100-distance[i]), (int) (100-distance[i])));
            g2d.drawLine(-i*linespace,(int) (-200/distance[i]),-i*linespace,(int) (200/distance[i]));
        }
        //Left hand rays
        for(int i = rayamt/2+1; i < rayamt;i++){
            g2d.setColor(new Color((int) (100-distance[i]), (int) (100-distance[i]), (int) (100-distance[i])));
            g2d.drawLine((i-rayamt/2)*linespace,(int) (-200/distance[i]),(i-rayamt/2)*linespace,(int) (200/distance[i]));
        }



    }



    @Override
    public void actionPerformed(ActionEvent e) {
        repaint();
        if(W){
            pos = pos.add(rays[0].multiply(walkspeed));
        }
        if(S){
            pos = pos.subtract(rays[0].multiply(walkspeed));
        }
        if(D){
            for(int i = 0; i < rayamt; i++) {
                rays [i] = rays[i].rotate(turnspeed);
            }
        }
        if(A){
            for(int i = 0; i < rayamt; i++) {
                rays [i] = rays[i].rotate(-turnspeed);
            }
        }


        for(int i = 0 ; i < rayamt; i ++){
            distance[i] = rays[i].length();
            intersection[i] = new Vector(pos.x+rays[i].x,pos.y+rays[i].y);
        }


        for (int r = 0; r < rayamt;r++) {
            for(int i = 0; i < lines.size();i++){
                double x1 = lines.get(i).a.x;
                double y1 = lines.get(i).a.y;
                double x2 = lines.get(i).b.x;
                double y2 = lines.get(i).b.y;
                double x3 = pos.x;
                double y3 = pos.y;
                double x4 = pos.x+rays[r].x;
                double y4 = pos.y+rays[r].y;
                double denom = (x1 - x2) * (y3 - y4) - (y1 - y2) * (x3 - x4);

                if(denom == 0 )
                    continue;

                double px = ((x1 * y2 - y1 * x2) * (x3 - x4) - (x1 - x2) * (x3 * y4 - y3 * x4)) / denom;
                double py = ((x1 * y2 - y1 * x2) * (y3 - y4) - (y1 - y2) * (x3 * y4 - y3 * x4)) / denom;

                if(px<Math.min(x1,x2)||px>Math.max(x1,x2)){
                    continue;
                }
                if(px<Math.min(x3,x4)||px>Math.max(x3,x4)){
                    continue;
                }
                if(py<Math.min(y1,y2)||py>Math.max(y1,y2)){
                    continue;
                }
                if(py<Math.min(y3,y4)||py>Math.max(y3,y4)){
                    continue;
                }
                double tempdist = Math.sqrt(Math.pow(x3 - px,2)+Math.pow(y3 - py,2));
                if(tempdist < distance[r]){
                    distance[r] = tempdist;
                    intersection[r] = new Vector(px,py);
                    //System.out.println(tempdist);
                }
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