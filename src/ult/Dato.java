package ult;

import java.util.ArrayList;
import java.util.List;

import repast.simphony.context.Context;
import repast.simphony.engine.schedule.ScheduledMethod;
import repast.simphony.space.continuous.ContinuousSpace;
import repast.simphony.space.continuous.NdPoint;
import repast.simphony.space.graph.Network;
import repast.simphony.space.grid.Grid;
import repast.simphony.util.ContextUtils;
import ult.Cluster.Fasi_Cluster;

public class Dato {
	private ContinuousSpace<Object> space;
	private Grid<Object> grid;
	private int id ; 
	
	private List<Cluster> clusters ;
	private int idcluster = -1 ;
	private int idclusterv = -1 ;
	
	
	enum Fasi_Dato {PrimaFase,Testing,K_Means};
	
	private Fasi_Dato f = Fasi_Dato.PrimaFase;
	private int nSwap ; //numero di volte che viene ripetuto lo swap ; 
	private int iterations; //numero di iterazioni che viene ripetuto per una configurazione ; 
		

	public Dato(ContinuousSpace<Object> space, Grid<Object> grid , int id , List<Cluster> clusters , int nSwap ,int iterations) {
		this.space = space;
		this.grid = grid;
		this.id = id ;
		this.clusters = clusters ;
		this.nSwap = nSwap ; 
		this.iterations = iterations ; 
		
		if(nSwap == 0) {
			this.f = Fasi_Dato.K_Means ; 
		}
	}
	
	
	public int getidCluster() {
		return idcluster ; 
	}
	
	public void setFase() {
		this.f = Fasi_Dato.Testing ; 
	}

	
	@ScheduledMethod(start = 1, interval = 2)
	public void step() {
		
		System.out.println("Fase Dato : "+this.f);

		NdPoint pt = space.getLocation(this);
		
		
		double distanzaMinima = Double.MAX_VALUE;
		
		for(int i = 0 ; i < clusters.size() ; i++) {	
			double x = space.getLocation(this.clusters.get(i)).getX() ;
			double y = space.getLocation(this.clusters.get(i)).getY() ;
			NdPoint centroide = new NdPoint(x,y);
			double distanza = (double) space.getDistance(pt,centroide);
			
			if (distanza < distanzaMinima) {
				distanzaMinima = distanza ; 
				idcluster = i ;
			}
		}
				
		if(this.idclusterv == -1) {
			Context<Object> context = ContextUtils.getContext(this.clusters.get(idcluster));
			Network<Object> net = (Network<Object>)context.getProjection("clustering");
			net.addEdge(this,this.clusters.get(idcluster));			
		}
		
		if(this.idclusterv != -1 && this.idclusterv != this.idcluster) {
			
			Context<Object> contextv = ContextUtils.getContext(this.clusters.get(idclusterv));
			Network<Object> netv = (Network<Object>)contextv.getProjection("clustering");
			netv.removeEdge(netv.getEdge(this,this.clusters.get(idclusterv)));
			
			Context<Object> context = ContextUtils.getContext(this.clusters.get(idcluster));
			Network<Object> net = (Network<Object>)context.getProjection("clustering");
			net.addEdge(this,this.clusters.get(idcluster));	
		}

		this.idclusterv = this.idcluster ;
		
		if(this.f.equals(Fasi_Dato.K_Means)) {
			this.clusters.get(idcluster).addsee(distanzaMinima);
		}
		else if(this.f.equals(Fasi_Dato.Testing)) {
			this.clusters.get(idcluster).addseeC(distanzaMinima);
			iterations--;
			if(iterations==0) {
				nSwap--;
				if(this.nSwap == 0) {
					this.f = Fasi_Dato.K_Means;
				}
				else {
					iterations = 4 ;
					this.f = Fasi_Dato.PrimaFase;
				}
			}
		}
		else {
			if(this.clusters.get(idcluster).fase().equals(Fasi_Cluster.Partizione_Iniziale) ||
				this.clusters.get(idcluster).fase().equals(Fasi_Cluster.TestSwap)) {
				this.f = Fasi_Dato.Testing;
			}
		}
		
	}
	
}
