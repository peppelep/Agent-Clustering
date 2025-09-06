package ult;

public class Fase {

	private enum Fasi_Cluster {Inizializzazione,Partizione_Iniziale,
						Swap,TestSwap,Update,Final_Tuning};
						
	private enum Fasi_Dato {Testing,K_Means};
	
	public static Fasi_Cluster swapC() {
		return Fasi_Cluster.Swap ;
	}
	
	public Fasi_Dato testing() {
		return Fasi_Dato.Testing ;
	}
	
	public Fasi_Dato kmeans() {
		return Fasi_Dato.K_Means ;
	}
	
	
}


