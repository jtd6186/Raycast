public class Line {
    public Vector a;
    public Vector b;
    public Line(Vector a, Vector b){
        this.a = a;
        this.b = b;
    }
    public Line(double x1,double y1,double x2,double y2){
        a = new Vector(x1,y1);
        b = new Vector(x2,y2);
    }
    public Line add(double n,double m){
        return new Line(a.x+n,a.y+m,b.x+n,b.y+m);
    }
    public Line subtract(double n,double m){
        return new Line(a.x-n,a.y-m,b.x-n,b.y-m);
    }
}
