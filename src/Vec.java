public class Vec {
    public float x;
    public float y;
    
    public Vec(float x, float y){
        this.x = x;
        this.y = y;
    }

    public Vec add(float x, float y){
        this.x += x;
        this.y += y;
        return this;
    }
    public Vec add(Vec vec){
        this.x += vec.x;
        this.y += vec.y;
        return this;
    }
    public Vec sub(float x, float y){
        this.x -= x;
        this.y -= y;
        return this;
    }
    public Vec sub(Vec vec){
        this.x -= vec.x;
        this.y -= vec.y;
        return this;
    }

    public Vec scalarMult(float value){
        this.x *= value;
        this.y *= value;
        return this;
    }
    public Vec scalarMult(Vec vector){
        this.x *= vector.x;
        this.y *= vector.y;
        return this;
    }
    public Vec scalarDiv(float value){
        this.x /= value;
        this.y /= value;
        return this;
    }
    public Vec scalarDiv(Vec vector){
        this.x /= vector.x;
        this.y /= vector.y;
        return this;
    }

    public float dot(float x, float y){
        return (this.x * x) + (this.y * y);
    }
    public float dot(Vec vector){
        return (this.x * vector.x) + (this.y * vector.y);
    }

    public float atan2(){
        return (float) Math.atan2(y, x);
    }
    public Vec rotateBy(float theta){
        this.x = (float) (x*Math.cos(theta) - y*Math.sin(theta));
        this.y = (float) (x*Math.sin(theta) + y*Math.cos(theta));
        return this;
    }

    public float mag(){
        return (float) Math.sqrt((this.x * this.x) + (this.y * this.y));
    }

    public Vec normalize(){
        double m = this.mag();
        this.x /= m;
        this.y /= m;
        return this;
    }

    public Vec getCopy(){
        return new Vec(this.x, this.y);
    }
}
