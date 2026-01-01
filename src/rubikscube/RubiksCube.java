/* RubiksCube.java
 * 
 * Meant to simulate a rubiks cube and moves that can be made on it.
 * 
 * Main code for cube written by Igor Shinkar
 * additional functions to help with solving process by Monem Moheq 
*/

package rubikscube;

import java.io.*;
import java.util.Arrays;

public class RubiksCube {

    private static int FRONT = 0;
    private static int BACK = 1;
    private static int RIGHT = 2;
    private static int LEFT = 3;
    private static int UP = 4;
    private static int DONW = 5;

    // current state of the cube
    private char state[][][];


    /**
     * a static method that creates the initial state of the cube
     *
     * @return
     */
    private static char[][][] createSolvedState() {
        char[][][] c = new char[6][3][3];
        for (int i = 0; i < 3; i++) {
            for (int j = 0; j < 3; j++) {
                c[FRONT][i][j] = 'W';
                c[BACK][i][j] = 'Y';
                c[RIGHT][i][j] = 'B';
                c[LEFT][i][j] = 'G';
                c[UP][i][j] = 'O';
                c[DONW][i][j] = 'R';
            }
        }
        return c;
    }

    private static char solvedState[][][] = createSolvedState();

    /**
     * default constructor
     * Creates a Rubik's Cube in an initial state:
     */
    public RubiksCube() {
        state = RubiksCube.createSolvedState();
    }

    /**
     * Checks that the color is good
     * and sets state[face][i][j] = color
     */
    private void setColor(int face, int i, int j, char color) throws IncorrectFormatException{
        if (color == 'W' || color == 'Y'
                || color == 'B' || color == 'G'
                || color == 'O' || color == 'R')
            state[face][i][j] = color;
        else
            throw new IncorrectFormatException("Bad color:" + color);
    }
    /**
     * @param fileName
     * @throws IOException
     * @throws IncorrectFormatException Creates a Rubik's Cube from the description in fileName
     */
    public RubiksCube(String fileName) throws IOException, IncorrectFormatException {
        FileReader file = new FileReader(fileName);
        BufferedReader input = new BufferedReader(file);

        try {
            String s[] = new String[9];
            for (int i = 0; i < 9; i++) {
                s[i] = input.readLine();
            }

            state = new char[6][3][3];
            for (int i = 0; i < 3; i++)
                for (int j = 0; j < 3; j++) {
                    setColor(UP,i,j,s[i].charAt(j + 3));
                    setColor(LEFT,i,j,s[i + 3].charAt(j));
                    setColor(FRONT,i,j,s[i + 3].charAt(j + 3));
                    setColor(RIGHT,i,j,s[i + 3].charAt(j + 6));
                    setColor(BACK,i,j,s[i + 3].charAt(j + 9));
                    setColor(DONW,i,j,s[i + 6].charAt(j + 3));
                }
        } catch (Exception ex) {
            throw new IncorrectFormatException(ex.toString());
        }
    }

    /**
     * gets 4 squares in the cube and rotates the colors
     * -->-->-->--
     * ^         |
     * |_________|
     */
    private void rotate4(int ind1[], int ind2[], int ind3[], int ind4[]) {
        char tmp = state[ind4[0]][ind4[1]][ind4[2]];
        state[ind4[0]][ind4[1]][ind4[2]] = state[ind3[0]][ind3[1]][ind3[2]];
        state[ind3[0]][ind3[1]][ind3[2]] = state[ind2[0]][ind2[1]][ind2[2]];
        state[ind2[0]][ind2[1]][ind2[2]] = state[ind1[0]][ind1[1]][ind1[2]];
        state[ind1[0]][ind1[1]][ind1[2]] = tmp;
    }

    // rotates the side clockwise
    private void rotateOneSide(int side) {
        rotate4(new int[]{side, 0, 0}, new int[]{side, 0, 2}, new int[]{side, 2, 2}, new int[]{side, 2, 0});
        rotate4(new int[]{side, 0, 1}, new int[]{side, 1, 2}, new int[]{side, 2, 1}, new int[]{side, 1, 0});
    }

    /**
     * the six functions moveF, moveB, moveR, moveL, moveU, moveD
     */
    private void moveF() {
        rotateOneSide(FRONT);
        // update the four faces adjacent to F
        rotate4(new int[]{UP, 2, 0}, new int[]{RIGHT, 0, 0}, new int[]{DONW, 0, 2}, new int[]{LEFT, 2, 2});
        rotate4(new int[]{UP, 2, 1}, new int[]{RIGHT, 1, 0}, new int[]{DONW, 0, 1}, new int[]{LEFT, 1, 2});
        rotate4(new int[]{UP, 2, 2}, new int[]{RIGHT, 2, 0}, new int[]{DONW, 0, 0}, new int[]{LEFT, 0, 2});
    }
    private void moveB() {
        rotateOneSide(BACK);
        // update the four faces adjacent to B
        rotate4(new int[]{UP, 0, 2}, new int[]{LEFT, 0, 0}, new int[]{DONW, 2, 0}, new int[]{RIGHT, 2, 2});
        rotate4(new int[]{UP, 0, 1}, new int[]{LEFT, 1, 0}, new int[]{DONW, 2, 1}, new int[]{RIGHT, 1, 2});
        rotate4(new int[]{UP, 0, 0}, new int[]{LEFT, 2, 0}, new int[]{DONW, 2, 2}, new int[]{RIGHT, 0, 2});
    }
    private void moveR() {
        rotateOneSide(RIGHT);
        // update the four faces adjacent to R
        rotate4(new int[]{FRONT, 2, 2}, new int[]{UP, 2, 2}, new int[]{BACK, 0, 0}, new int[]{DONW, 2, 2});
        rotate4(new int[]{FRONT, 1, 2}, new int[]{UP, 1, 2}, new int[]{BACK, 1, 0}, new int[]{DONW, 1, 2});
        rotate4(new int[]{FRONT, 0, 2}, new int[]{UP, 0, 2}, new int[]{BACK, 2, 0}, new int[]{DONW, 0, 2});
    }
    private void moveL() {
        rotateOneSide(LEFT);
        // update the four faces adjacent to L
        rotate4(new int[]{BACK, 2, 2}, new int[]{UP, 0, 0}, new int[]{FRONT, 0, 0}, new int[]{DONW, 0, 0});
        rotate4(new int[]{BACK, 1, 2}, new int[]{UP, 1, 0}, new int[]{FRONT, 1, 0}, new int[]{DONW, 1, 0});
        rotate4(new int[]{BACK, 0, 2}, new int[]{UP, 2, 0}, new int[]{FRONT, 2, 0}, new int[]{DONW, 2, 0});
    }
    private void moveU() {
        rotateOneSide(UP);
        // update the four faces adjacent to U
        rotate4(new int[]{BACK, 0, 0}, new int[]{RIGHT, 0, 0}, new int[]{FRONT, 0, 0}, new int[]{LEFT, 0, 0});
        rotate4(new int[]{BACK, 0, 1}, new int[]{RIGHT, 0, 1}, new int[]{FRONT, 0, 1}, new int[]{LEFT, 0, 1});
        rotate4(new int[]{BACK, 0, 2}, new int[]{RIGHT, 0, 2}, new int[]{FRONT, 0, 2}, new int[]{LEFT, 0, 2});
    }
    private void moveD() {
        rotateOneSide(DONW);
        // update the four faces adjacent to D
        rotate4(new int[]{LEFT, 2, 0}, new int[]{FRONT, 2, 0}, new int[]{RIGHT, 2, 0}, new int[]{BACK, 2, 0});
        rotate4(new int[]{LEFT, 2, 1}, new int[]{FRONT, 2, 1}, new int[]{RIGHT, 2, 1}, new int[]{BACK, 2, 1});
        rotate4(new int[]{LEFT, 2, 2}, new int[]{FRONT, 2, 2}, new int[]{RIGHT, 2, 2}, new int[]{BACK, 2, 2});
    }

    public void makeMove(char c) {
        if (c == 'F')
            moveF();
        else if (c == 'B')
            moveB();
        else if (c == 'R')
            moveR();
        else if (c == 'L')
            moveL();
        else if (c == 'U')
            moveU();
        else if (c == 'D')
            moveD();
        else
            throw new IllegalArgumentException("Incorrect move: " + c);
    }

    /**
     * @param moves Applies the sequence of moves on the Rubik's Cube
     */
    public void applyMoves(String moves) {
        for (char c: moves.toCharArray())
            makeMove(c);
    }

    /**
     * returns true if the current state of the Cube is solved,
     */
    public boolean isSolved() {
        for (int i = 0; i < 6; i++)
            for (int j = 0; j < 3; j++)
                for (int k = 0; k < 3; k++)
                    if (state[i][j][k] != solvedState[i][j][k])
                        return false;
        return true;
    }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < 3; i++) {
            sb.append("   ");
            sb.append("" + state[UP][i][0] + state[UP][i][1] + state[UP][i][2] + "\n");
        }

        for (int i = 0; i < 3; i++) {
            sb.append("" + state[LEFT][i][0] + state[LEFT][i][1] + state[LEFT][i][2]);
            sb.append("" + state[FRONT][i][0] + state[FRONT][i][1] + state[FRONT][i][2]);
            sb.append("" + state[RIGHT][i][0] + state[RIGHT][i][1] + state[RIGHT][i][2]);
            sb.append("" + state[BACK][i][0] + state[BACK][i][1] + state[BACK][i][2] + "\n");
        }

        for (int i = 0; i < 3; i++) {
            sb.append("   ");
            sb.append("" + state[DONW][i][0] + state[DONW][i][1] + state[DONW][i][2] + "\n");
        }

        return sb.toString();
    }

    /**
     *
     * @param moves
     * @return the order of the sequence of moves
     */
    public static int order(String moves) {
        RubiksCube cube = new RubiksCube();
        cube.applyMoves(moves);
        int ord = 1;
        while (!cube.isSolved()) {
            cube.applyMoves(moves);
            ord++;
        }
        return ord;
    }


    public char[][][] getState(){

        return state;

    }

    public void cubeCopy(RubiksCube OG){

        for (int i = 0; i < 3; i++) {
            for (int j = 0; j < 3; j++) {
                state[FRONT][i][j] = OG.getState()[FRONT][i][j];
                state[BACK][i][j] = OG.getState()[BACK][i][j];
                state[RIGHT][i][j] = OG.getState()[RIGHT][i][j];
                state[LEFT][i][j] = OG.getState()[LEFT][i][j];
                state[UP][i][j] = OG.getState()[UP][i][j];
                state[DONW][i][j] = OG.getState()[DONW][i][j];
            }
        }
        
    }

    @Override
    public boolean equals(Object obj){

        if (obj == null) {
            return false;
        }

        if (obj.getClass() != this.getClass()) {
            return false;
        }

        final RubiksCube other = (RubiksCube) obj;

        return Arrays.deepEquals(this.getState(), other.getState());

    }

    @Override
    public int hashCode(){
        return java.util.Arrays.deepHashCode(this.getState());
    }

    

    //calculates an integer, corresponding to the index of a certain corner
    //orrientation in the corner orrientation data base
    //uses base 3 number system to calculate this
    public int getCornerOrientationIndex() {
        int index = 0;
        int powerOfThree = 1;

        // we check the first 7 corners (0 to 6). 
        // because the 8th is implied by the others
        for (int i = 0; i < 7; i++) {
            index += getCornerTwist(i) * powerOfThree;
            powerOfThree *= 3;
        }
        return index;
    }

    //helper function for corner orientation,
    //gives a number based on how it's twisted
    private int getCornerTwist(int cornerIndex) {
        char upOrDown = ' ';
        char side1 = ' ';
        
        // map corner indices to specific array locations based on your topology
        switch (cornerIndex) {
            
            case 0: 
                upOrDown = state[UP][0][0];
                side1    = state[LEFT][0][0]; 
                break;
            case 1: 
                upOrDown = state[UP][0][2];
                side1    = state[RIGHT][0][2];
                break;
            case 2: 
                upOrDown = state[UP][2][2];
                side1    = state[FRONT][0][2];
                break;
            case 3: 
                upOrDown = state[UP][2][0];
                side1    = state[LEFT][0][2];
                break;

            //bottom layer corners
            case 4: 
                upOrDown = state[DONW][0][0];
                side1    = state[LEFT][2][2];
                break;
            case 5: 
                upOrDown = state[DONW][0][2];
                side1    = state[FRONT][2][2];
                break;
            case 6: 
                upOrDown = state[DONW][2][2];
                side1    = state[RIGHT][2][2];
                break;
            
        }

        //we use orange and red as the reference to tell if the twist is correct
        if (upOrDown == 'O' || upOrDown == 'R') {
            return 0;
        }
        
        if (side1 == 'O' || side1 == 'R') {
            return 1;
        }

        return 2;
    }

    //similar to corner orientation indexer
    public int getEdgeOrientationIndex() {
        int index = 0;
        int powerOfTwo = 1;

        for (int i = 0; i < 11; i++) {
            index += getEdgeFlip(i) * powerOfTwo;
            powerOfTwo *= 2;
        }
        return index;
    }

    //gives us 0 or 1 based on if corner is considered flipped,
    //similar to corner twist function
    private int getEdgeFlip(int edgeIndex) {
        char sticker = ' ';

        switch (edgeIndex) {
            //edges on top layer
            case 0: 
                sticker = state[UP][0][1];
                break;
            case 1: 
                sticker = state[UP][1][2];
                break;
            case 2: 
                sticker = state[UP][2][1];
                break;
            case 3: 
                sticker = state[UP][1][0];
                break;

            //edges on middle layer
            case 4: 
                sticker = state[FRONT][1][2];
                break;
            case 5: 
                sticker = state[FRONT][1][0];
                break;
            case 6: 
                sticker = state[BACK][1][2];
                break;
            case 7: 
                sticker = state[BACK][1][0];
                break;

            // edges on bottom layer
            case 8:
                sticker = state[DONW][0][1];
                break;
            case 9: 
                sticker = state[DONW][1][2];
                break;
            case 10: 
                sticker = state[DONW][2][1];
                break;
            case 11: 
                sticker = state[DONW][1][0];
                break;
        }

    

        //correct orientaiton for edges on top and bottom layer is red and orange should
        //be facing down respectively
        if (edgeIndex <= 3 || edgeIndex >= 8) {
            if (sticker == 'O' || sticker == 'R') {
                return 0;
            } else {
                return 1; 
            }
        }
        
        //correct orientation for edges in middle layre, should have white on front face,
        //and yellow on back facing if correct
        else {
            if (sticker == 'W' || sticker == 'Y') {
                return 0;
            } else {
                return 1;
            }
        }
    }


    //simple implementation of manhattan distance to hopefully help with heuristic
    //just counts faces that are on the wrong side
    public int poorManhattan(){

        //count how many tiles are on the wrong face
        int count = 0;
        char[] colour = {'W', 'Y', 'B', 'G', 'R', 'O'};
        
        for(int k = 0; k < 5; k++){

            for(int i = 0; i< 3; i++){

                for(int j = 0; j < 3; j++){

                    if(getState()[k][i][j] != colour[k]) count++;

                }

            }
        }

        return count/12;
    }

    //calculates index for PDB
    public int getCornerPermutationIndex() {
        int[] permutation = new int[8];

        //find which corners are in each position
        for (int i = 0; i < 8; i++) {
            permutation[i] = getCornerId(i);
        }
        
        int index = 0;

        for (int i = 0; i < 7; i++) {
            int countSmaller = 0;
            
            //count peices that are less than current peice
            for (int j = i + 1; j < 8; j++) {
                if (permutation[j] < permutation[i]) {
                    countSmaller++;
                }
            }
            // Add to index based on factorial place value
            index += countSmaller * FACTORIALS[7 - i];
        }
        return index;
    }

    //computed factorial values so we don't hve to compute them each time
    private static final int[] FACTORIALS = {1, 1, 2, 6, 24, 120, 720, 5040};

    //function for identifying position of each corner
    private int getCornerId(int cornerSlot) {
        char c1 = ' ', c2 = ' ', c3 = ' ';

        //get stickers at indicated location
        switch (cornerSlot) {
            case 0: // ULB 
                c1 = state[UP][0][0]; c2 = state[LEFT][0][0]; c3 = state[BACK][0][2];
                break;
            case 1: // URB 
                c1 = state[UP][0][2]; c2 = state[RIGHT][0][2]; c3 = state[BACK][0][0];
                break;
            case 2: // and so on...
                c1 = state[UP][2][2]; c2 = state[RIGHT][0][0]; c3 = state[FRONT][0][2];
                break;
            case 3: 
                c1 = state[UP][2][0]; c2 = state[LEFT][0][2]; c3 = state[FRONT][0][0];
                break;
            case 4:
                c1 = state[DONW][0][0]; c2 = state[LEFT][2][2]; c3 = state[FRONT][2][0];
                break;
            case 5:
                c1 = state[DONW][0][2]; c2 = state[RIGHT][2][0]; c3 = state[FRONT][2][2];
                break;
            case 6: 
                c1 = state[DONW][2][2]; c2 = state[RIGHT][2][2]; c3 = state[BACK][2][0];
                break;
            case 7: 
                c1 = state[DONW][2][0]; c2 = state[LEFT][2][0]; c3 = state[BACK][2][2];
                break;
        }

        //sorting the peices so we have less cases to consider
        String idString = getSortedString(c1, c2, c3);

        //System.out.println(idString);
        
        //maps the corner based on colour to an index
        switch (idString) {
            case "GOY": return 0; 
            case "BOY": return 1; 
            case "BOW": return 2; 
            case "GOW": return 3;
            case "GRW": return 4;
            case "BRW": return 5;
            case "BRY": return 6;
            case "GRY": return 7; 
            //just incase
            default: return 0; 
        }
    }

    //sorting the string
    private String getSortedString(char c1, char c2, char c3) {

        char[] chars = {c1, c2, c3};
        java.util.Arrays.sort(chars);

        return new String(chars);
    }

    //phase 2 edge indexing, analogous to corner permutation indexing
    public int getPhase2EdgePermutationIndex() {
        // will be indexing according to UB:0, UR:1, UF:2, UL:3, DF:8, DR:9, DB:10, DL:11
        int[] indices = {0, 1, 2, 3, 8, 9, 10, 11};
        int[] permutation = new int[8];
        
        for (int i = 0; i < 8; i++) {
            int rawId = getEdgeId(indices[i]);
            
            //mapping id's
            if (rawId < 4) {
                permutation[i] = rawId; 
            } else {
                permutation[i] = rawId - 4;
            }
        }

        //calculating indexing
        int index = 0;
        for (int i = 0; i < 7; i++) {
            int countSmaller = 0;
            for (int j = i + 1; j < 8; j++) {
                if (permutation[j] < permutation[i]) {
                    countSmaller++;
                }
            }
            index += countSmaller * FACTORIALS[7 - i];
        }
        return index;
    }

    //phase 2 for middle layer of edges
    public int getPhase2SlicePermutationIndex() {

        
        int[] indices = {4, 5, 6, 7};
        int[] permutation = new int[4];

        for (int i = 0; i < 4; i++) {
            int rawId = getEdgeId(indices[i]);
            
            permutation[i] = rawId - 4;
        }

        int index = 0;
        
        for (int i = 0; i < 3; i++) {
            int countSmaller = 0;
            for (int j = i + 1; j < 4; j++) {
                if (permutation[j] < permutation[i]) {
                    countSmaller++;
                }
            }
            index += countSmaller * FACTORIALS[3 - i]; 
        }
        return index;
    }

    //gets the ID of edge in each position
    //UB:0, UR:1, UF:2, UL:3, FR:4, FL:5, BL:6, BR:7, DF:8, DR:9, DB:10, DL:11
    private int getEdgeId(int edgeSlot) {
        char c1 = ' ', c2 = ' ';

        //getting colours on the specified edge
        switch (edgeSlot) {

            //top
            case 0: 
                c1 = state[UP][0][1]; c2 = state[BACK][0][1]; break;
            case 1: 
                c1 = state[UP][1][2]; c2 = state[RIGHT][0][1]; break;
            case 2:
                c1 = state[UP][2][1]; c2 = state[FRONT][0][1]; break;
            case 3: 
                c1 = state[UP][1][0]; c2 = state[LEFT][0][1]; break;

            //middle
            case 4: 
                c1 = state[FRONT][1][2]; c2 = state[RIGHT][1][0]; break;
            case 5: 
                c1 = state[FRONT][1][0]; c2 = state[LEFT][1][2]; break;
            case 6: 
                c1 = state[BACK][1][2]; c2 = state[LEFT][1][0]; break;
            case 7: 
                c1 = state[BACK][1][0]; c2 = state[RIGHT][1][2]; break;

            //bottom
            case 8: 
                c1 = state[DONW][0][1]; c2 = state[FRONT][2][1]; break;
            case 9: 
                c1 = state[DONW][1][2]; c2 = state[RIGHT][2][1]; break;
            case 10: 
                c1 = state[DONW][2][1]; c2 = state[BACK][2][1]; break;
            case 11: 
                c1 = state[DONW][1][0]; c2 = state[LEFT][2][1]; break;
        }

        
        
        //sorting but for two chars
        char[] chars = {c1, c2};
        java.util.Arrays.sort(chars);
        String sorted = new String(chars);

        //mapping
        switch (sorted) {
            
            case "OY": return 0; 
            case "BO": return 1; 
            case "OW": return 2; 
            case "GO": return 3; 

            
            case "BW": return 4; 
            case "GW": return 5; 
            case "GY": return 6; 
            case "BY": return 7; 

            
            case "RW": return 8; 
            case "BR": return 9; 
            case "RY": return 10;
            case "GR": return 11; 
            
            default: return 0; 
        }
    }    

    //similar to previous indexers
    public int getUDSliceIndex() {
        int index = 0;
        int powerOfTwo = 1;

        for (int i = 0; i < 12; i++) {
            
            //checking slot i
            if (isMiddleSlicePiece(i)) {
                index += powerOfTwo;
            }
            powerOfTwo *= 2;
        }
        return index;
    }

    private boolean isMiddleSlicePiece(int slotIndex) {
        int edgeID = getEdgeId(slotIndex); 

        return (edgeID >= 4 && edgeID <= 7);
    }

    public static void main(String[] args) {
        System.out.println(RubiksCube.order("RU"));
    }


    
}
