/* 
 * Solves Rubiks Cube
 * java rubikscube.Solver testcases/scramble00.txt sol.txt 
 * provide scramble number, solution will appear in the sol.txt if a solution is found
*/


package rubikscube;

import java.io.File;
import java.io.IOException;
import java.io.PrintWriter;
import java.lang.invoke.MethodHandles;
import java.util.*;

import rubikscube.DataBase;
import rubikscube.RubiksCube;

public class Solver {
	
	public static byte[] cornerDB = new byte[2187];
	public static byte[] edgeDB = new byte[2048];
	public static byte[] cornerPermDB = new byte[40320];
	public static byte[] sliceDB = new byte[4096];
	public static byte[] p2EdgeDB = new byte[40320];
	public static byte[] p2SliceDB = new byte[24];


    public static String movesToNeighbour(int i){

		String movesMade = "";
		char[] moves = {'F', 'B', 'R', 'L', 'U', 'D'};

		char move = moves[(int)Math.floor(i/3)];

		for(int j = 0; j < (i % 3) + 1; j++){
			movesMade = movesMade + move;
		}

		return movesMade;
	}

	public static ArrayList<RubiksCube> generateNeighbours(RubiksCube myCube){
		
		ArrayList<RubiksCube> neighbours = new ArrayList<RubiksCube>();

		char[] moves = {'F', 'B', 'R', 'L', 'U', 'D'};
		
		for(int i = 0; i < 6; i++){

			RubiksCube Copy1 = new RubiksCube();
			RubiksCube Copy2 = new RubiksCube();
			RubiksCube Copy3 = new RubiksCube();

			Copy1.cubeCopy(myCube);
			Copy2.cubeCopy(myCube);
			Copy3.cubeCopy(myCube);
			
			ArrayList<RubiksCube> copies = new ArrayList<>();

			copies.add(Copy1);
			copies.add(Copy2);
			copies.add(Copy3);

			for(int j = 0; j < 3; j++){
				
				for(int k = 0; k < j + 1; k++){
					copies.get(j).makeMove(moves[i]);
				}

				neighbours.add(copies.get(j));

			}
		}

		return neighbours;
	}

	public static String movesToPhase2Neighbour(int i) {
		
		if (i == 0) return "FF";
		if (i == 1) return "BB";
		if (i == 2) return "RR";
		if (i == 3) return "LL";

		if (i == 4) return "U";
		if (i == 5) return "UU";
		if (i == 6) return "UUU";


		if (i == 7) return "D";
		if (i == 8) return "DD";
		if (i == 9) return "DDD";

		return "";
	}

	public static ArrayList<RubiksCube> generatePhase2Neighbours(RubiksCube myCube){
		
		ArrayList<RubiksCube> neighbours = new ArrayList<RubiksCube>();

		char[] moves = {'F', 'B', 'R', 'L', 'U', 'D'};
		
		for(int i = 0; i < 4; i++){

			RubiksCube Copy = new RubiksCube();

			Copy.cubeCopy(myCube);

			Copy.makeMove(moves[i]);
			Copy.makeMove(moves[i]);

			neighbours.add(Copy);
		}

		for(int i = 4; i < 6; i++){

			RubiksCube Copy1 = new RubiksCube();
			RubiksCube Copy2 = new RubiksCube();
			RubiksCube Copy3 = new RubiksCube();

			Copy1.cubeCopy(myCube);
			Copy2.cubeCopy(myCube);
			Copy3.cubeCopy(myCube);
			
			ArrayList<RubiksCube> copies = new ArrayList<>();

			copies.add(Copy1);
			copies.add(Copy2);
			copies.add(Copy3);

			for(int j = 0; j < 3; j++){
				
				for(int k = 0; k < j + 1; k++){
					copies.get(j).makeMove(moves[i]);
				}

				neighbours.add(copies.get(j));

			}
		}

		
		return neighbours;
	}

    public static int getPhase1Heuristic(RubiksCube cube){

		int h1 = cornerDB[cube.getCornerOrientationIndex()];
    	int h2 = edgeDB[cube.getEdgeOrientationIndex()];
    	int h3 = sliceDB[cube.getUDSliceIndex()];

		return Math.max(h1, Math.max(h2, h3));
	}

    public static int getPhase2Heuristic(RubiksCube cube) {
		
		int h1 = cornerPermDB[cube.getCornerPermutationIndex()];
		int h2 = p2EdgeDB[cube.getPhase2EdgePermutationIndex()];
		int h3 = p2SliceDB[cube.getPhase2SlicePermutationIndex()];

		return Math.max(h1, Math.max(h2, h3));
	}

	//helper class for the recursion
	private static class Result {
		String solution;      
		int nextThreshold;    
		
		public Result(String s, int n) { solution = s; 
			nextThreshold = n; 
		}
	}

	public static String TwoPhaseSolve(RubiksCube start) {
    
		//phase 1
		System.out.print("Starting Phase 1: ");
		String phase1Solution = IDASolvePhase1(start);
		System.out.println("Phase 1 Complete"); // Assuming order counts moves

		//phase 2 starting state
		RubiksCube phase2Start = new RubiksCube();
		phase2Start.cubeCopy(start);
		phase2Start.applyMoves(phase1Solution);

		//phase 2
		System.out.print("Starting Phase 2: ");
		String phase2Solution = IDASolvePhase2(phase2Start);
		System.out.println("Phase 2 Complete");

		// return total string
		return phase1Solution + phase2Solution;
	}

	private static String IDASolvePhase1(RubiksCube start) {
		int threshold = getPhase1Heuristic(start);

		while (true) {
			Result res = searchPhase1(start, 0, threshold, "");
			if (res.solution != null) return res.solution;
			if (res.nextThreshold == Integer.MAX_VALUE) return "Error: Phase 1 Fail";
			threshold = res.nextThreshold;
		}
	}

	//recursive searcher
	private static Result searchPhase1(RubiksCube current, int g, int bound, String path) {
		
		int h = getPhase1Heuristic(current);
		int f = g + h;

		if (f > bound) return new Result(null, f);

		//check if phase 1 done
		if (h == 0) {
			return new Result(path, 0);
		}

		int minNext = Integer.MAX_VALUE;
		
		// use regular neighbour finder
		ArrayList<RubiksCube> neighbours = generateNeighbours(current);

		for (int i = 0; i < neighbours.size(); i++) {
			String move = movesToNeighbour(i);
			
			// check for moves that undo what we just did
			if (isRedundantMove(path, move)) continue;

			Result res = searchPhase1(neighbours.get(i), g + 1, bound, path + move);
			
			if (res.solution != null) return res;
			if (res.nextThreshold < minNext) minNext = res.nextThreshold;
		}

		return new Result(null, minNext);
	}

	private static String IDASolvePhase2(RubiksCube start) {
		int threshold = getPhase2Heuristic(start);

		while (true) {

			Result res = searchPhase2(start, 0, threshold, "");
			if (res.solution != null) return res.solution;
			if (res.nextThreshold == Integer.MAX_VALUE) return "Error: Phase 2 Fail";
			threshold = res.nextThreshold;

		}

	}

	private static Result searchPhase2(RubiksCube current, int g, int bound, String path) {
		int h = getPhase2Heuristic(current);
		int f = g + h;

		if (f > bound) return new Result(null, f);

		//check if it's solved
		if (h == 0 && current.isSolved()) {
			return new Result(path, 0);
		}

		int minNext = Integer.MAX_VALUE;

		// use phase 2 neighbour generator
		ArrayList<RubiksCube> neighbours = generatePhase2Neighbours(current);

		for (int i = 0; i < neighbours.size(); i++) {
			String move = movesToPhase2Neighbour(i); 

			//check redundancy
			if (isRedundantPhase2(path, move)) continue;

			Result res = searchPhase2(neighbours.get(i), g + 1, bound, path + move);
			
			if (res.solution != null) return res;
			if (res.nextThreshold < minNext) minNext = res.nextThreshold;
		}
		return new Result(null, minNext);
	}

	private static boolean isRedundantPhase2(String history, String nextMove) {
		if (history.length() == 0) return false;

		//get last move
		char lastChar = history.charAt(history.length() - 1);
		
		//get next move face
		char nextFace = nextMove.charAt(0); // "UUU" -> 'U'

		if (lastChar == nextFace) return true;

		//speed up analogous moves
		if (lastChar == 'F' && nextFace == 'B') return true; 
		if (lastChar == 'R' && nextFace == 'L') return true; 
		if (lastChar == 'U' && nextFace == 'D') return true; 

		return false;
	}

	//this does not work, but something might go wrong if I remove it
	private static boolean isRedundantMove(String history, String nextMove) {
		
		if (history.length() == 0) return false;
		String lastMove = history.substring(history.lastIndexOf(" ") + 1);
		
		return false; 
	}

	public static void main(String[] args) {
//		System.out.println("number of arguments: " + args.length);
//		for (int i = 0; i < args.length; i++) {
//			System.out.println(args[i]);
//		}

		if (args.length < 2) {
			System.out.println("File names are not specified");
			System.out.println("usage: java " + MethodHandles.lookup().lookupClass().getName() + " input_file output_file");
			return;
		}
		
		
		// TODO
		File input = new File(args[0]);

		//RubiksCube cube;

		
		try {
            java.nio.file.Path cPath = java.nio.file.Paths.get("corner.db");
            java.nio.file.Path ePath = java.nio.file.Paths.get("edge.db");
            java.nio.file.Path cpPath = java.nio.file.Paths.get("corner_perm.db");
			java.nio.file.Path sPath = java.nio.file.Paths.get("slice.db");
			java.nio.file.Path p2ePath = java.nio.file.Paths.get("p2edge.db");
			java.nio.file.Path p2sPath = java.nio.file.Paths.get("p2slice.db");

            // Files.readAllBytes reads the whole file into the byte array
            cornerDB = java.nio.file.Files.readAllBytes(cPath);
            edgeDB = java.nio.file.Files.readAllBytes(ePath);
            cornerPermDB = java.nio.file.Files.readAllBytes(cpPath);
			sliceDB = java.nio.file.Files.readAllBytes(sPath);
			p2EdgeDB = java.nio.file.Files.readAllBytes(p2ePath);
			p2SliceDB = java.nio.file.Files.readAllBytes(p2sPath);
            System.out.println("PDBs loaded successfully.");
            
        } catch (Exception e) {
            //System.out.println("Error loading PDBs. Make sure you ran PDBGenerator first!");
            //e.printStackTrace();

			try{
				DataBase.generateCornerDB("corner.db");
				DataBase.generateEdgeDB("edge.db");
				DataBase.generateCornerPermDB("corner_perm.db");
				DataBase.generateSliceDB("slice.db");
				DataBase.generatePhase2EdgeDB("p2edge.db");
				DataBase.generatePhase2SliceDB("p2slice.db");

				java.nio.file.Path cPath = java.nio.file.Paths.get("corner.db");
				java.nio.file.Path ePath = java.nio.file.Paths.get("edge.db");
				java.nio.file.Path cpPath = java.nio.file.Paths.get("corner_perm.db");
				java.nio.file.Path sPath = java.nio.file.Paths.get("slice.db");
				java.nio.file.Path p2ePath = java.nio.file.Paths.get("p2edge.db");
				java.nio.file.Path p2sPath = java.nio.file.Paths.get("p2slice.db");

				// Files.readAllBytes reads the whole file into the byte array
				cornerDB = java.nio.file.Files.readAllBytes(cPath);
				edgeDB = java.nio.file.Files.readAllBytes(ePath);
				cornerPermDB = java.nio.file.Files.readAllBytes(cpPath);
				sliceDB = java.nio.file.Files.readAllBytes(sPath);
				p2EdgeDB = java.nio.file.Files.readAllBytes(p2ePath);
				p2SliceDB = java.nio.file.Files.readAllBytes(p2sPath);

				System.out.println("PDBs loaded successfully.");

			}catch (Exception e1){
				System.out.println("Error in generating PDB's, io excpetion");
			}

			

        }

		try {

			RubiksCube cube = new RubiksCube(args[0]);
			String sol = TwoPhaseSolve(cube);
			
			System.out.println(sol);
			File output = new File(args[1]);
			PrintWriter out = new PrintWriter(output);
			out.print(sol);

			out.close();

		}catch(Exception e){
			System.out.println(e);
		}

		//String sol = BFSsolve(cube);

	

	}
}