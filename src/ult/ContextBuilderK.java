package ult;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

import repast.simphony.context.Context;
import repast.simphony.context.DefaultContext;
import repast.simphony.context.space.continuous.ContinuousSpaceFactory;
import repast.simphony.context.space.continuous.ContinuousSpaceFactoryFinder;
import repast.simphony.context.space.graph.NetworkBuilder;
import repast.simphony.context.space.grid.GridFactory;
import repast.simphony.context.space.grid.GridFactoryFinder;
import repast.simphony.dataLoader.ContextBuilder;
import repast.simphony.engine.environment.RunEnvironment;
import repast.simphony.parameter.Parameters;
import repast.simphony.random.RandomHelper;
import repast.simphony.space.continuous.ContinuousSpace;
import repast.simphony.space.continuous.NdPoint;
import repast.simphony.space.continuous.RandomCartesianAdder;
import repast.simphony.space.continuous.SimpleCartesianAdder;
import repast.simphony.space.grid.Grid;
import repast.simphony.space.grid.GridBuilderParameters;
import repast.simphony.space.grid.SimpleGridAdder;
import repast.simphony.space.grid.WrapAroundBorders;

public class ContextBuilderK implements ContextBuilder<Object> {

	@Override
	public Context build(Context<Object> context) {
		context.setId("KMeans");

		NetworkBuilder<Object> netBuilder = new NetworkBuilder<Object>("clustering", context, true);
		netBuilder.buildNetwork();

		List<Cluster> c = new ArrayList<Cluster>();
		List<Dato> dati = new ArrayList<Dato>();

		/*
		// PARAMETRI PRESI DALL'ESECUZIONE CORRENTE

		ContinuousSpaceFactory spaceFactory = ContinuousSpaceFactoryFinder.createContinuousSpaceFactory(null);
		ContinuousSpace<Object> space = spaceFactory.createContinuousSpace("space", context,
				new RandomCartesianAdder<Object>(), new repast.simphony.space.continuous.WrapAroundBorders(), 50, 50);

		GridFactory gridFactory = GridFactoryFinder.createGridFactory(null);
		Grid<Object> grid = gridFactory.createGrid("grid", context, new GridBuilderParameters<Object>(
				new WrapAroundBorders(), new SimpleGridAdder<Object>(), true, 100, 100));

		Parameters params = RunEnvironment.getInstance().getParameters();

		int cluster_count = (Integer) params.getValue("cluster_count");
		String path = "/Users/giuseppelepore/Desktop/Tesi/TestCluster.txt";
		File f = new File(path);
		FileWriter fw = null ;;
		
		try {
			fw = new FileWriter(f);
		} catch (IOException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
		
		
		
		BufferedWriter bw = new BufferedWriter(fw);
		
		int nSwap = 5 ; 
		int iterations = 4 ; 
		
		for (int i = 0; i < cluster_count; i++) {
			Cluster cl = new Cluster(space, grid, i , cluster_count , nSwap , iterations);
			context.add(cl);
			c.add(cl);
		}

		int data_count = (Integer) params.getValue("data_count");
		for (int i = 0; i < data_count; i++) {
			context.add(new Dato(space, grid, i, c , nSwap , iterations));
		}
		
		*/
		
		// PARAMETRI PRESI DA FILE

		ContinuousSpaceFactory spaceFactory = ContinuousSpaceFactoryFinder.createContinuousSpaceFactory(null);
		ContinuousSpace<Object> space = spaceFactory.createContinuousSpace("space", context,
				new RandomCartesianAdder<Object>(), new repast.simphony.space.continuous.WrapAroundBorders(), 50, 50);

		GridFactory gridFactory = GridFactoryFinder.createGridFactory(null);
		Grid<Object> grid = gridFactory.createGrid("grid", context, new GridBuilderParameters<Object>(
				new WrapAroundBorders(), new SimpleGridAdder<Object>(), true, 100, 100));

		String path1 = "/Users/giuseppelepore/Desktop/Tesi/s1-cb.txt";
		
		try {
			File file = new File(path1);
			BufferedReader filebuf = new BufferedReader(new FileReader(file));
			
			String nextStr;
			
			nextStr = filebuf.readLine();
			
			int contc = 0;
			int n = 0 ; 
			
			List<Double> coordinate = new ArrayList<Double>();
			
			while (nextStr != null) {
				
				String[] z = nextStr.split("\\s+");
				
				coordinate.add(Double.valueOf(z[0])/20000);
				coordinate.add(Double.valueOf(z[1])/20000);
				
				Cluster cl = new Cluster(space, grid, contc , n , 0 , 0);
				
				NdPoint pt = new NdPoint(coordinate.get(0),coordinate.get(1));
				
				context.add(cl);
				space.moveTo(cl , pt.getX() , pt.getY()) ;
				c.add(cl);
				contc++;
				
				
				coordinate.remove(0);
				coordinate.remove(0);
				nextStr = filebuf.readLine();
			}
			
			filebuf.close();		
		}
		catch (IOException e) {
			e.printStackTrace();
		}
		
		String path2 = "/Users/giuseppelepore/Desktop/Tesi/s1.txt";

		try {
			File file2 = new File(path2);
			BufferedReader filebuf2 = new BufferedReader(new FileReader(file2));
			
			String nextStr2;
			
			nextStr2 = filebuf2.readLine();
			
			int cont = 0;
			
			List<Double> coordinate2 = new ArrayList<Double>();
			
			while (nextStr2 != null) {
				
				String[] z2 = nextStr2.split("\\s+");
				
				coordinate2.add(Double.valueOf(z2[1])/20000);
				coordinate2.add(Double.valueOf(z2[2])/20000);
				
				System.out.println(coordinate2.get(0));
				System.out.println(coordinate2.get(1));
				
				Dato d = new Dato(space, grid, cont , c , 0 , 0);
				context.add(d);
				NdPoint pt = new NdPoint(coordinate2.get(0),coordinate2.get(1));
				space.moveTo(d , pt.getX() , pt.getY()) ;
				cont++;
						
				coordinate2.remove(0);
				coordinate2.remove(0);
				nextStr2 = filebuf2.readLine();
			}		
			filebuf2.close();		
		}
		catch (IOException e) {
			e.printStackTrace();
		}
	
		for (Object obj : context.getObjects(Object.class)) {
			NdPoint pt = space.getLocation(obj);
			grid.moveTo(obj, (int) pt.getX(), (int) pt.getY());
		}

		if (RunEnvironment.getInstance().isBatch()) {
			RunEnvironment.getInstance().endAt(20);
		}

		return context;
	}

}
