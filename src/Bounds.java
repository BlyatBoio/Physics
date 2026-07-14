public class Bounds {
    public float x;
    public float y;
    public float w;
    public float h;
    public float maxX;
    public float maxY;

    public Bounds() {
        this(0, 0, 0, 0);
    }

    public Bounds(float x, float y, float w, float h) {
        this.x = x;
        this.y = y;
        this.w = w;
        this.h = h;
        this.maxX = x + w;
        this.maxY = y + h;
    }

    public void setX(float x) {
        this.x = x;
        this.maxX = this.x + this.w;
    }
    public void setY(float y) {
        this.y = y;
        this.maxY = this.y + this.h;
    }
    public void setW(float w) {
        this.w = w;
        this.maxX = this.x + this.w;
    }
    public void setH(float h) {
        this.h = h;
        this.maxY = this.y + this.h;
    }

    public void set(float x, float y, float w, float h) {
        this.x = x;
        this.y = y;
        this.w = w;
        this.h = h;
        this.maxX = x + w;
        this.maxY = y + h;
    }
    public void setPosition(float x, float y) {
        this.x = x;
        this.y = y;
        this.maxX = this.x + this.w;
        this.maxY = this.y + this.h;
    }
    public void setSize(float w, float h) {
        this.w = w;
        this.h = h;
        this.maxX = this.x + this.w;
        this.maxY = this.y + this.h;
    }

    public Bounds copy(){
        return new Bounds(this.x, this.y, this.w, this.h);
    }
}
