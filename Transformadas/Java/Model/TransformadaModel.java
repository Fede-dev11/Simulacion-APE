package Model;
import java.util.Random;
public class TransformadaModel {
    private final int n;
    private final double[] u;
    private final double[] tasas={0.5,1.0,2.0};
    public TransformadaModel(int n,long seed){
        this.n=n; u=new double[n]; Random r=new Random(seed);
        for(int i=0;i<n;i++)u[i]=r.nextDouble();
    }
    public double[] getU(){return u;}
    public double[] getTasas(){return tasas;}
    public double[] exponencial(double lambda){
        if(lambda<=0)throw new IllegalArgumentException("lambda debe ser > 0");
        double[] x=new double[n]; for(int i=0;i<n;i++)x[i]=-Math.log(1-u[i])/lambda; return x;
    }
    public static double media(double[] x){double s=0;for(double v:x)s+=v;return s/x.length;}
    public static double varianza(double[] x){double m=media(x),s=0;for(double v:x)s+=(v-m)*(v-m);return s/(x.length-1);}
}
