import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Component;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Rectangle;
import java.awt.Toolkit;
import java.util.Arrays;
import java.util.Random;

public class Draw extends Component{
    String[] callstack = new String[0];
    float strokeWt = 1;

    @Override
    public void paint(Graphics G){
        Graphics2D g2 = (Graphics2D)G;

        for (String callstack1 : callstack) {
            String[] callItem = callstack1.split(","); // split the current call item into its given args and type
            // filter the current call item by type
            switch (callItem[0]) {
                case "F" -> g2.setColor(new Color(Float.parseFloat(callItem[1]), Float.parseFloat(callItem[2]), Float.parseFloat(callItem[3])));
                case "SW" -> strokeWt = Float.parseFloat(callItem[1]);
                case "R" -> g2.fillRect(Integer.parseInt(callItem[1]), Integer.parseInt(callItem[2]), Integer.parseInt(callItem[3]), Integer.parseInt(callItem[4]));
                case "SQ" -> g2.fillRect(Integer.parseInt(callItem[1]), Integer.parseInt(callItem[2]), Integer.parseInt(callItem[3]), Integer.parseInt(callItem[4]));
                case "C" -> g2.fillOval(Integer.parseInt(callItem[1]), Integer.parseInt(callItem[2]), Integer.parseInt(callItem[3]), Integer.parseInt(callItem[4]));
                case "E" -> g2.fillOval(Integer.parseInt(callItem[1]), Integer.parseInt(callItem[2]), Integer.parseInt(callItem[3]), Integer.parseInt(callItem[4]));
                case "Txt" -> g2.drawString(callItem[1], Integer.parseInt(callItem[2]), Integer.parseInt(callItem[3]));
                case "L" -> {
                    BasicStroke s = new BasicStroke(strokeWt);
                    g2.setStroke(s);
                    g2.drawLine(Integer.parseInt(callItem[1]), Integer.parseInt(callItem[2]), Integer.parseInt(callItem[3]), Integer.parseInt(callItem[4]));
                }
                case "BG" -> {
                    g2.setColor(new Color(Float.parseFloat(callItem[1]), Float.parseFloat(callItem[2]), Float.parseFloat(callItem[3])));
                    Rectangle b = g2.getClipBounds();
                    g2.fillRect(0, 0, b.width, b.height);
                }
            }
        }
        callstack = new String[0];
        Toolkit.getDefaultToolkit().sync();
    }
    public void background(float R, float G, float B){
        R /= 255;
        G /= 255;
        B /= 255;
        addToCallstack("BG,"+R+","+G+","+B);
    }
    public void fill(float R, float G, float B){
        R /= 255;
        G /= 255;
        B /= 255;
        addToCallstack("F,"+R+","+G+","+B);
    }
    public void fill(int[] color){
        addToCallstack("F,"+color[0]+","+color[1]+","+color[2]);
    }
    public void randomFill(){
        Random r = new Random();
        addToCallstack("F,"+r.nextFloat(0,1)+","+r.nextFloat(0,1)+","+r.nextFloat(0,1));
    }
    public void strokeWeight(float weight){
        addToCallstack("SW,"+weight);
    }
    public void rect(int x, int y, int w, int h){
        addToCallstack("R,"+x+","+y+","+w+","+h);
    }
    public void square(int x, int y, int s){
        addToCallstack("SQ,"+x+","+y+","+s+","+s);
    }
    public void circle(int x, int y, int r){
        addToCallstack("C,"+x+","+y+","+r+","+r);
    }
    public void ellipse(int x, int y, int w, int h){
        addToCallstack("E,"+x+","+y+","+w+","+h);
    }
    public void line(int x1, int y1, int x2, int y2){
        addToCallstack("L,"+x1+","+y1+","+x2+","+y2);
    }
    public void text(String txt, int x, int y){
        addToCallstack("Txt,"+txt+","+x+","+y);
    }
    public void addToCallstack(String value){
        String[] newArr = Arrays.copyOf(callstack, callstack.length + 1);
        newArr[callstack.length] = value;
        callstack = newArr;
    }
}
