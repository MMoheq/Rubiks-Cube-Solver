package rubikscube;

import java.io.FileOutputStream;
import java.io.IOException;
import java.util.ArrayDeque;
import java.util.Arrays;
import java.util.Queue;

public class DataBase {


    private static final String[] MOVES = {"F", "B", "R", "L", "U", "D"};

    //corner orientation database
    public static void generateCornerDB(String filename) throws IOException {
        
        byte[] table = new byte[2187];
        Arrays.fill(table, (byte) -1); 

        //queue for BFS
        Queue<RubiksCube> q = new ArrayDeque<>();
        RubiksCube start = new RubiksCube();
        
        //mark start state in array
        int startIndex = start.getCornerOrientationIndex();
        table[startIndex] = 0;
        q.add(start);

        int visitedCount = 1;

        // loop for BFS
        while (!q.isEmpty()) {
            RubiksCube current = q.poll();
            int currentIndex = current.getCornerOrientationIndex();
            int currentDist = table[currentIndex];

            //trying moves
            for (String move : MOVES) {
                
                RubiksCube next = new RubiksCube();
                next.cubeCopy(current); 
                next.makeMove(move.charAt(0)); 

                int nextIndex = next.getCornerOrientationIndex();

                //if we haven't seen this orientation pattern before then...
                if (table[nextIndex] == -1) {
                    table[nextIndex] = (byte) (currentDist + 1);
                    visitedCount++;
                    q.add(next);
                }
            }
        }
        
        System.out.println("Corner DB Generated. States found: " + visitedCount + "/2187");

        //write to the file
        try (FileOutputStream fos = new FileOutputStream(filename)) {
            fos.write(table);
        }
    }

    //similar to last data base
    public static void generateEdgeDB(String filename) throws IOException {
        
        byte[] table = new byte[2048];
        Arrays.fill(table, (byte) -1);

        Queue<RubiksCube> q = new ArrayDeque<>();
        RubiksCube start = new RubiksCube(); 
        
        int startIndex = start.getEdgeOrientationIndex();
        table[startIndex] = 0;
        q.add(start);

        int visitedCount = 1;

        while (!q.isEmpty()) {
            RubiksCube current = q.poll();
            int currentIndex = current.getEdgeOrientationIndex();
            int currentDist = table[currentIndex];

            for (String move : MOVES) {
                RubiksCube next = new RubiksCube();
                next.cubeCopy(current);
                next.makeMove(move.charAt(0));

                int nextIndex = next.getEdgeOrientationIndex();

                if (table[nextIndex] == -1) {
                    table[nextIndex] = (byte) (currentDist + 1);
                    visitedCount++;
                    q.add(next);
                }
            }
        }

        System.out.println("Edge DB Generated. States found: " + visitedCount + "/2048");

        try (FileOutputStream fos = new FileOutputStream(filename)) {
            fos.write(table);
        }
    }


	//this gives data base that records minimum distance from a certain corner permutation,
	//ie where each corner is poitioned
	public static void generateCornerPermDB(String filename) throws IOException {
		System.out.println("Generating Corner Permutation PDB...");
		
		byte[] table = new byte[40320];
		Arrays.fill(table, (byte) -1);

		Queue<RubiksCube> q = new ArrayDeque<>();
		RubiksCube start = new RubiksCube();
		
		int startIndex = start.getCornerPermutationIndex();
		table[startIndex] = 0;
		q.add(start);

		int visitedCount = 1;

		
		while (!q.isEmpty()) {
			RubiksCube current = q.poll();
			int currentIndex = current.getCornerPermutationIndex();
			int currentDist = table[currentIndex];

			// supposedly corner permutation doesn't go beyond depth 11
			if (currentDist >= 11) continue; 

			for (String move : MOVES) {
				RubiksCube next = new RubiksCube();
				next.cubeCopy(current);
				next.makeMove(move.charAt(0));

				int nextIndex = next.getCornerPermutationIndex();

				if (table[nextIndex] == -1) {
					table[nextIndex] = (byte) (currentDist + 1);
					visitedCount++;
					q.add(next);
				}
			}
		}

		System.out.println("Corner Perm DB Generated. States: " + visitedCount + "/40320");

		try (FileOutputStream fos = new FileOutputStream(filename)) {
			fos.write(table);
		}
	}


	public static void generateSliceDB(String filename) throws IOException {
		System.out.println("Generating Slice PDB...");
		
		// Size = 2^12 = 4096
		byte[] table = new byte[4096];
		Arrays.fill(table, (byte) -1);

		Queue<RubiksCube> q = new ArrayDeque<>();
		RubiksCube start = new RubiksCube();
		
		int startIndex = start.getUDSliceIndex();
		table[startIndex] = 0;
		q.add(start);

		int visitedCount = 1;

		while (!q.isEmpty()) {
			RubiksCube current = q.poll();
			int currentIndex = current.getUDSliceIndex();
			int currentDist = table[currentIndex];

			for (String move : MOVES) {
				RubiksCube next = new RubiksCube();
				next.cubeCopy(current);
				next.makeMove(move.charAt(0));

				int nextIndex = next.getUDSliceIndex();

				if (table[nextIndex] == -1) {
					table[nextIndex] = (byte) (currentDist + 1);
					visitedCount++;
					q.add(next);
				}
			}
		}

		System.out.println("Slice DB Generated. States: " + visitedCount + "/4096");

		try (FileOutputStream fos = new FileOutputStream(filename)) {
			fos.write(table);
		}
	}

	//moves allowed in Phase 2
	//
	private static final String[] PHASE2_MOVES = {
		"FF", "BB", "RR", "LL", 
		"U", "UU", "UUU", 
		"D", "DD", "DDD"};

	public static void generatePhase2EdgeDB(String filename) throws IOException {
		System.out.println("Generating Phase 2 Edge Permutation PDB...");
		
		// size = 8! 
		byte[] table = new byte[40320];
		Arrays.fill(table, (byte) -1);

		Queue<RubiksCube> q = new ArrayDeque<>();
		RubiksCube start = new RubiksCube();
		
		int startIndex = start.getPhase2EdgePermutationIndex();
		table[startIndex] = 0;
		q.add(start);

		int visited = 1;

		while (!q.isEmpty()) {
			RubiksCube current = q.poll();
			int idx = current.getPhase2EdgePermutationIndex();
			int dist = table[idx];

			for (String move : PHASE2_MOVES) {
				RubiksCube next = new RubiksCube();
				next.cubeCopy(current);
				next.applyMoves(move); 

				int nextIdx = next.getPhase2EdgePermutationIndex();
				
				if (table[nextIdx] == -1) {
					table[nextIdx] = (byte) (dist + 1);
					visited++;
					q.add(next);
				}
			}
		}
		System.out.println("Phase 2 Edge DB Done. States: " + visited + "/40320");
		try (FileOutputStream fos = new FileOutputStream(filename)) { fos.write(table); }
	}

	public static void generatePhase2SliceDB(String filename) throws IOException {

		System.out.println("Generating Phase 2 Slice Permutation PDB...");
		
		byte[] table = new byte[24];
		Arrays.fill(table, (byte) -1);

		Queue<RubiksCube> q = new ArrayDeque<>();
		RubiksCube start = new RubiksCube();
		
		table[start.getPhase2SlicePermutationIndex()] = 0;
		q.add(start);
		int visited = 1;

		while (!q.isEmpty()) {
			RubiksCube current = q.poll();
			int idx = current.getPhase2SlicePermutationIndex();
			int dist = table[idx];

			for (String move : PHASE2_MOVES) {
				RubiksCube next = new RubiksCube();
				next.cubeCopy(current);
				next.applyMoves(move);

				int nextIdx = next.getPhase2SlicePermutationIndex();
				
				if (table[nextIdx] == -1) {
					table[nextIdx] = (byte) (dist + 1);
					visited++;
					q.add(next);
				}
			}
		}

		System.out.println("Phase 2 Slice DB Done. States: " + visited + "/24");
		try (FileOutputStream fos = new FileOutputStream(filename)) { fos.write(table); }
	}
}