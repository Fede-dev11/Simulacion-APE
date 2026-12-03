import Model.TransformadaModel;
import View.TransformadaView;
import java.io.*;
public class Main {
    public static void main(String[] args)throws IOException{
        TransformadaModel model=new TransformadaModel(10000,42);
        TransformadaView view=new TransformadaView("Resultados");
        double[] u=model.getU();
        double[] tasas=model.getTasas(); double[][] muestras=new double[tasas.length][];
        for(int i=0;i<tasas.length;i++){
            muestras[i]=model.exponencial(tasas[i]);
        }
        view.guardarResultados(u,tasas,muestras);
    }
}
