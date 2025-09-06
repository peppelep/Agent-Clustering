package ult;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardOpenOption;
import java.util.ArrayList;
import java.util.List;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardOpenOption;

import org.apache.commons.math3.random.RandomAdaptor;
import org.openxmlformats.schemas.drawingml.x2006.main.impl.CTSystemColorImpl;

import repast.simphony.context.Context;
import repast.simphony.engine.environment.RunEnvironment;
import repast.simphony.engine.schedule.ScheduledMethod;
import repast.simphony.space.continuous.ContinuousSpace;
import repast.simphony.space.continuous.NdPoint;
import repast.simphony.space.graph.Network;
import repast.simphony.space.grid.Grid;
import repast.simphony.util.ContextUtils;


public class Cluster {
	private ContinuousSpace<Object> space;
	private Grid<Object> grid;
	private int id;
	
	private double see = Double.MAX_VALUE;
	private double seeC = 0 ; 
		
	private int n ; //numero di Cluster
	
	private int nSwap ; //numero di volte che viene ripetuto lo swap ;  
	private int iterations ; //numero di iterazioni che viene ripetuto per una configurazione ; 
	private int u ; //uguale a nSwap , ma lo usiamo per stampe finali 
	private int v ; //uguale a iterations , ma lo usiamo per stampe finali 
	
	enum Fasi_Cluster {Partizione_Iniziale, Swap, TestSwap, Update, Final_Tuning};
	
	private Double x;
	private Double y; //coordinate della partizione prima dei vari scambi 
	private Double xs;
	private Double ys; //coordinate della partizione dopo dei vari scambi
	
	private Fasi_Cluster f = Fasi_Cluster.Partizione_Iniziale;
	
	
	private int maxTick = 100 ; 
	private int contatoreTick = 0 ; 
	
	

	public Cluster(ContinuousSpace<Object> space, Grid<Object> grid, int id , int n , int nSwap ,int iterations) {
		this.space = space;
		this.grid = grid;
		this.id = id;
		this.n = n ; 
		this.nSwap = nSwap ; 
		this.u = nSwap ; 
		this.iterations = iterations ; 
		this.v = iterations ;
		
		if(nSwap == 0) {
			this.f = Fasi_Cluster.Final_Tuning ; 
		}

		
	}

	public double getsee() {
		return see ;
	}
	
	public synchronized void addsee(double distanza) {
		this.see += distanza*distanza ; 
	}
	

	public double getseeC() {
		return this.seeC ;
	}
	
	public synchronized void addseeC(double distanza) {
		this.seeC += distanza*distanza ; 
	}
	
	public double seeTotale() {
		double see = 0 ;
		System.out.println(this.getId());
		for(Object o : space.getObjects()) {
			if(o instanceof Cluster) {
				Cluster c = (Cluster) o ;
				System.out.println(c.getId()+" "+c.getsee());
				see += c.getsee() ;
			}
			
		}
		return see ;
	}

	public double seecTotale() {
		double seeC = 0 ;
		for(Object o : space.getObjects()) {
			if(o instanceof Cluster) {
				Cluster c = (Cluster) o ;
				seeC += c.getseeC() ;
			}
			
		}
		return seeC ;
	}
	
	
	
	
	public int getId() {
		return id;
	}
	
	public Fasi_Cluster fase() {
		return this.f;
	}

	@ScheduledMethod(start = 2, interval = 2)
	public void step() throws IOException {	
				
		if(this.f.equals(Fasi_Cluster.Final_Tuning)) {
			this.contatoreTick++;
			if(this.contatoreTick == this.maxTick) {
				if(this.id == 0) {
					double valoreFinale = this.seeTotale() ; 
					Path path = Paths.get("/Users/giuseppelepore/Desktop/Tesi/TestCluster2.txt");
					String text = "\n"+this.n+" "+this.u+" "+this.v+" "+this.maxTick+" "+valoreFinale;
		 
					try {
						Files.write(path, text.getBytes(), StandardOpenOption.APPEND);
						System.out.println("Successfully written bytes to the file");
		        } catch (IOException e) {
		            e.printStackTrace();
		        }
					
				RunEnvironment.getInstance().endRun();
			}			
			}
		}
		
		System.out.println("Fase Cluster "+this.f);	
		
		if(f.equals(Fasi_Cluster.Swap)) {
			// memorizzo l'attuale posizione 
			x = space.getLocation(this).getX() ;
			y = space.getLocation(this).getY() ;
			
			this.seeC = 0 ;
			
			//un centroide puo cambiare posizione se otteniamo un valore random minore di 1/n
			Double valoreCasuale = Math.random() ;
			if(valoreCasuale <= (1/this.n)) {
				System.out.println("Mi sono spostato");
				xs = Math.random()*50 ; 
				ys = Math.random()*50 ; 
				space.moveTo(this, xs , ys) ;
			}
			
			this.f = Fasi_Cluster.TestSwap ; 
		}
		
		else if(this.f.equals(Fasi_Cluster.Update)) {
			
			nSwap--;
					
			
			if(this.seecTotale() < this.see ) {
				
				space.moveTo(this,xs,ys);
				if(nSwap > 0) {
					see = this.seecTotale() ;
					iterations = 4 ;
					this.f = Fasi_Cluster.Swap;
				}
				else {
					this.f = Fasi_Cluster.Final_Tuning ; 
				}
			}
				
			else {
				
				space.moveTo(this,x,y);
				if(nSwap > 0) {
					iterations = 4 ;
					this.f = Fasi_Cluster.Swap;
				}
				else { 
					this.f = Fasi_Cluster.Final_Tuning ; 
				}
			}
		}
		
		else {
			
			seeC = 0 ; 
			
			if(this.contatoreTick != this.maxTick) {
				see = 0 ; 
			}
			
			if(this.f.equals(Fasi_Cluster.Partizione_Iniziale)) {
				
				x = space.getLocation(this).getX() ;
				y = space.getLocation(this).getY() ;
				
				xs = space.getLocation(this).getX() ;
				ys = space.getLocation(this).getY() ;
				
				this.f = Fasi_Cluster.TestSwap ;
			}
			
						
			Context<Object> context = ContextUtils.getContext(this);
			Network<Object> net = (Network<Object>) context.getProjection("clustering");

			List<Dato> dati = new ArrayList<Dato>();
			for (Object o : net.getAdjacent(this)) {
				if (o instanceof Dato) {
					dati.add((Dato) o);
				}
			}
			int x = 0;
			int y = 0;
			int nx;
			int ny;
			int cont = 0;
			

			for (Dato d : dati) {				
								
				x += space.getLocation(d).getX();
				y += space.getLocation(d).getY();
				cont++;
			}		
			
			if (cont != 0) {
				nx = x / cont;
				ny = y / cont;

				NdPoint centroide = new NdPoint(nx, ny);
				space.moveTo(this, centroide.getX(), centroide.getY());
			}
			
			if(this.f.equals(Fasi_Cluster.TestSwap)) {	
				iterations--;
				if (iterations == 0){
					this.f = Fasi_Cluster.Update; // vado a verificare a seguito di un calcolo del see , se la nuova configurazione è ottimale
				}
			}
			
		}
	}
}
