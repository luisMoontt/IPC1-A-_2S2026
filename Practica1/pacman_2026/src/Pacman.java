
import java.util.Objects;
import java.util.Scanner;
import java.util.concurrent.ThreadLocalRandom;

public class Pacman {
    public static void main(String[] args){
        Scanner sc = new Scanner(System.in);
        String[][] records = new String[100][100];
        mainMenu(records);

    }
    public static void mainMenu(String[][] records){
        int op = 0;
        Scanner sc = new Scanner(System.in);

        while(op != 3) {
            clean();
            System.out.println("=== MAIN MENU ===");
            System.out.println("1. Start");
            System.out.println("2. Game Record");
            System.out.println("3. Exit");
            op = sc.nextInt();
            switch(op){
                case 1:
                    startMenu(records, sc);
                    break;
                case 2:
                    clean();
                    System.out.println("PLAYER    SCORE");
                    System.out.println("");
                    for (int i = 0; i < records.length; i++) {
                        if (records[i][0] == null) {
                            break;
                        }
                        for (int j = 0; j < records[i].length; j++) {
                            System.out.print((records[i][j] != null ? records[i][j] : ""));
                            System.out.print("  ");
                        }
                    }
                    sc.nextLine();
                    System.out.println();
                    sc.nextLine();
                    break;
                case 3:
                    System.exit(0);
                    break;
                default:
                    System.out.println("ERROR Try again");
                    break;
            }
        }
    }
    public static void startMenu(String[][] records, Scanner sc){
        boolean loop = false;
        String name = "";
        String boardType = "";
        int pPrizes = 0;
        int pWalls = 0;
        int pGhosts = 0;
        System.out.println("Enter your player name...");
        name = sc.next();
        name = name.toUpperCase();
        do{
            System.out.println("Chose a Board Type [S] small [B] big");
            boardType = sc.next();
            boardType = boardType.toUpperCase();
            if(Objects.equals(boardType,"S") || Objects.equals(boardType, "B")){
                System.out.println("Prizes [1-40]% :");
                pPrizes = sc.nextInt();
                if (pPrizes >= 1 && pPrizes <= 40){
                    System.out.println("Walls [1-20]% :");
                    pWalls= sc.nextInt();
                    if (pWalls >= 1 && pWalls <= 20){
                        System.out.println("Ghosts [1-20]% :");
                        pGhosts = sc.nextInt();
                        if (pGhosts >= 1 && pGhosts <= 20) {
                            loop = false;
                        } else{
                            loop = true;
                            System.out.println("ERROR, Prizes can only be 1-20");
                        }
                    } else {
                        loop = true;
                        System.out.println("ERROR, Walls can only be 1-20");
                    }
                } else {
                    loop = true;
                    System.out.println("ERROR, Prizes can only be 1-40");
                }
            } else {
                loop = true;
                System.out.println("ERROR, Board type can only be [S] or [B]");
            }
        }while(loop);
        startGame(sc, name, boardType, pPrizes, pWalls, pGhosts, records);
    }
    public static void startGame(Scanner sc, String name, String boardType, int pPrizes, int pWalls, int pGhosts, String[][] records){
        int board_r = 1, board_c = 1, nPrizes, nWalls, nGhosts, specialPrizes, p_col= 0, p_row = 0;
        int score=0;
        int lives=3;
        int state=0;
        String move = " ";
        boolean loop = true;

        if (Objects.equals(boardType, "S")){
            board_r = 5;
            board_c = 6;
        } else {
            board_r = 10;
            board_c = 10;
        }
        String[][] board = new String[board_r][board_c];

        for (int i=0; i < board.length; i++){
            for(int j=0; j < board[0].length; j++){
                board[i][j] = " ";
            }
        }
        if ((pPrizes*board_c*board_r)/100 < 1){
            nPrizes = 2;
        } else {
            nPrizes = (pPrizes*board_c*board_r)/100;
        }
        if ((pWalls*board_c*board_r)/100 < 1){
            nWalls = 1;
        } else {
            nWalls = (pWalls*board_c*board_r)/100;
        }
        if ((pGhosts*board_c*board_r)/100 < 1){
            nGhosts = 1;
        } else {
            nGhosts = (pGhosts*board_c*board_r)/100;
        }

        // COLOCANDO PREMIOS
        specialPrizes = ThreadLocalRandom.current().nextInt(0, nPrizes*3/5);
        System.out.println(nPrizes-specialPrizes);
        System.out.println(specialPrizes);
        setSpaces(board, nPrizes-specialPrizes, "0");
        setSpaces(board, specialPrizes, "$");
        // COLOCANDO PAREDES
        setSpaces(board, nWalls, "X");
        // COLOCANDO FANTASMAS
        setSpaces(board, nGhosts, "@");

        clean();
        printArcade(board, boardType);

        //COLOCAR PACMAN
        boolean loop2 = true;
        while (loop2){
            System.out.println("Select a row for spawn between "+"[1 - "+board.length+"]");
            p_row = sc.nextInt();
            System.out.println("Select a column for spawn between "+"[1 - "+board[0].length+"]");
            p_col = sc.nextInt();

            if ((p_row >= 1 && p_row<= board.length)&&(p_col >= 1 && p_col<= board[0].length)){
                if(Objects.equals(board[p_row-1][p_col-1], " ")){
                    board[p_row-1][p_col-1] = "<";
                    loop2 = false;
                } else {
                    System.out.println("ERROR, This space is occupied");
                    sc.nextLine();
                }
            } else {
                System.out.println("ERROR, These coordinates are not exists");
                sc.nextLine();
            }
        }
        inGame(board, boardType, name, score, lives, state, records);
    }
    public static void inGame(String[][] board, String boardType, String name, int score, int lives, int state, String[][] records){
        boolean loop = true;
        boolean loop2 = true;
        boolean loop3 = false;
        int p_row=0, p_col=0;
        int op = 0;
        String move = "";
        Scanner sc = new Scanner(System.in);

        switch (state){
            case 0:
                for (int i = 0; i < board.length; i++) {
                    for (int j = 0; j < board[0].length; j++) {
                        if (board[i][j].equals("<")) {
                            p_row = i+1;
                            p_col = j+1;
                            loop3= true;
                            break;
                        }
                    }
                    if (loop3) break;
                }

                while (loop){
                    clean();
                    System.out.println("_____________________________");
                    System.out.println("| PLAYER: "+name);
                    System.out.println("| SCORE: "+score);
                    System.out.println("| LIVES: "+lives);
                    System.out.println("_____________________________");
                    printArcade(board, boardType);
                    System.out.println("Press.. [W][A][S][D] to move or [F] to Pause..");
                    move = sc.next().toUpperCase();
                    switch (move){
                        //case "W":
                        case "8":
                            movePlayer(board, boardType, name, score, lives, (p_row-1), (p_col), records);
                            break;
                        //case "A":
                        case "4":
                            movePlayer(board, boardType, name, score, lives, (p_row), (p_col-1), records);
                            break;
                        //case "S":
                        case "5":
                            movePlayer(board, boardType, name, score, lives, (p_row+1), (p_col), records);
                            break;
                        //case "D":
                        case "6":
                            movePlayer(board, boardType, name, score, lives, (p_row), (p_col+1), records);
                            break;
                        case "F":
                            loop2 = true;
                            while(loop2){
                                clean();
                                System.out.println("_____________________________");
                                System.out.println("| PLAYER: "+name);
                                System.out.println("| SCORE: "+score);
                                System.out.println("| LIVES: "+lives);
                                System.out.println("_____________________________");
                                System.out.println(" GAME IN PAUSE...");
                                System.out.println("1. Save Game");
                                System.out.println("2. Cancel");
                                op = sc.nextInt();
                                if(op == 2 || op ==1){
                                    if(op == 2){
                                        loop2 = false;
                                    }else{
                                        // GUARDAR
                                        sc.nextLine();
                                        mainMenu(saveGame(name, score, records));
                                        sc.nextLine();
                                    }
                                }else{
                                    sc.nextLine();
                                    System.out.print("ERROR, This is not a valid option");
                                    sc.nextLine();
                                }
                            }
                            break;
                        default:
                            sc.nextLine();
                            System.out.print("ERROR, This is not a valid option");
                            sc.nextLine();
                            break;
                    }
                }
                break;
            case 1:
                printGameOver(boardType, state);
                sc.nextLine();
                System.out.println("");
                sc.nextLine();
                mainMenu(saveGame(name, score, records));
                break;
            case 2:
                printGameOver(boardType, state);
                sc.nextLine();
                System.out.println("");
                sc.nextLine();
                mainMenu(saveGame(name, score, records));
                break;
        }

    }
    public static void movePlayer(String[][] board, String boardType, String name, int score, int lives, int m_row, int m_col, String[][] records) {
        String symbol = " ";
        if((m_row >= 1 && m_row <= board.length)&&(m_col >= 1 && m_col <= board[0].length)){
            symbol = board[m_row-1][m_col-1];

        } else if(board.length < m_row){
            m_row = 1;
            symbol = board[m_row-1][m_col-1];

        } else if (1 > m_row){
            m_row = board.length;
            symbol = board[m_row-1][m_col-1];

        } else if(board[0].length < m_col){
            //Check limite superior a col
            m_col = 1;
            symbol = board[m_row-1][m_col-1];

        } else if (1 > m_col){
            //Check limite inferior a 1
            m_col = board[0].length;
            symbol = board[m_row-1][m_col-1];
        }
        checkSymbol(board, symbol, boardType, name, score, lives, (m_row-1), (m_col-1), records);
    }
    public static void checkSymbol(String[][] board, String symbol, String boardType, String name, int score, int lives, int m_row, int m_col, String[][] records){
        boolean loop3 = false;
        int p_row = 0, p_col = 0, state = 0;

        for (int i = 0; i < board.length; i++) {
            for (int j = 0; j < board[0].length; j++) {
                if (board[i][j].equals("<")) {
                    p_row = i;
                    p_col = j;
                    loop3= true;
                    break;
                }
            }
            if (loop3) break;
        }

        switch(symbol){
            case "X":
                System.out.println("WALL");
                break;
            case " ":
                board[p_row][p_col] = " ";
                board[m_row][m_col] = "<";
                break;
            case "0":
                board[p_row][p_col] = " ";
                board[m_row][m_col] = "<";
                score = score + 10;
                loop3 = false;
                for (int i = 0; i < board.length; i++) {
                    for (int j = 0; j < board[0].length; j++) {
                        if (board[i][j].equals("0") || board[i][j].equals("$")) {
                            state = 0;
                            loop3= true;
                            break;
                        }
                    }
                    if (loop3) break;
                    state = 2;
                }
                break;
            case "$":
                board[p_row][p_col] = " ";
                board[m_row][m_col] = "<";
                score = score + 15;
                loop3 = false;
                for (int i = 0; i < board.length; i++) {
                    for (int j = 0; j < board[0].length; j++) {
                        if (board[i][j].equals("0") || board[i][j].equals("$")) {
                            state = 0;
                            loop3= true;
                            break;
                        }
                    }
                    if (loop3) break;
                    state = 2;
                }
                break;
            case "@":
                lives = lives-1;
                if (lives > 0){
                    board[p_row][p_col] = " ";
                    board[m_row][m_col] = "<";
                } else {
                    state = 1;
                }
                break;
            default:
                System.out.println("NO SE QUE PEOOOOOOOOOOOOOOOO");
                break;
        }
        inGame(board, boardType, name, score, lives, state, records);
    }
    public static void setSpaces(String[][] board, int n, String symbol){
        for (int i=0; i < n; i++){
            boolean loop = true;
            while (loop){
                int row = ThreadLocalRandom.current().nextInt(0, board.length);
                int col = ThreadLocalRandom.current().nextInt(0, board[0].length);
                if(Objects.equals(board[row][col], " ")){
                    board[row][col] = symbol;
                    loop = false;
                }
            }
        }
    }

    public static String[][] saveGame(String name, int score, String[][] records){

        for (int i = records.length - 1; i > 0; i--) {
            records[i][0] = records[i - 1][0];
            records[i][1] = records[i - 1][1];
        }
        records[0][0] = name;
        records[0][1] = String.valueOf(score);
        return records;
    }
    public static void printArcade(String[][] board, String boardType){
        if (Objects.equals(boardType, "S")){
            System.out.println("      _____________________");
            System.out.println("     /                    /|");
            System.out.println("   /____________________/  |");
            System.out.println("  |       PAC-MAN      |   |");
            System.out.println("  |   ===============  |   |");
            for (int i=0; i < board.length; i++){
                System.out.print("   |  | ");
                for(int j=0; j < board[0].length; j++) {
                    System.out.print(board[i][j] + " ");
                }
                System.out.println("|   |  |");
            }
            System.out.println("   |  ===============   |  |");
            System.out.println("  / _ _ _ _ _ _ _ _ _  /   |");
            System.out.println(" |                     |   |");
            System.out.println(" |         :V          |   |");
            System.out.println(" |                     |  /");
            System.out.println(" |_____________________|/");
            System.out.println();
        } else {
            System.out.println("      _____________________________");
            System.out.println("     /                            /|");
            System.out.println("   /____________________________/  |");
            System.out.println("  |           PAC-MAN          |   |");
            System.out.println("  |   =======================  |   |");
            for (int i=0; i < board.length; i++){
                System.out.print("   |  | ");
                for(int j=0; j < board[0].length; j++) {
                    System.out.print(board[i][j] + " ");
                }
                System.out.println("|   |  |");
            }
            System.out.println("   |  =======================   |  |");
            System.out.println("  / _ _ _ _ _ _ _ _ _ _ _ _ _  /   |");
            System.out.println(" |                             |   |");
            System.out.println(" |                             |   |");
            System.out.println(" |             :V              |   |");
            System.out.println(" |                             |  /");
            System.out.println(" |_____________________________|/");
            System.out.println();
        }
    }
    public static void printGameOver(String boardType, int state){
        clean();
        if (state == 1 && Objects.equals(boardType, "S")){
            System.out.println("      _____________________");
            System.out.println("     /                    /|");
            System.out.println("   /____________________/  |");
            System.out.println("  |       PAC-MAN      |   |");
            System.out.println("  |   ===============  |   |");
            System.out.println("   |  |             |   |  |");
            System.out.println("   |  |             |   |  |");
            System.out.println("   |  |  YOU LOSE   |   |  |");
            System.out.println("   |  |     :(      |   |  |");
            System.out.println("   |  |             |   |  |");
            System.out.println("   |  ===============   |  |");
            System.out.println("  / _ _ _ _ _ _ _ _ _  /   |");
            System.out.println(" |                     |   |");
            System.out.println(" |         :V          |   |");
            System.out.println(" |                     |  /");
            System.out.println(" |_____________________|/");
            System.out.println();
        } else if (state == 2 && Objects.equals(boardType, "S")){
            System.out.println("      _____________________");
            System.out.println("     /                    /|");
            System.out.println("   /____________________/  |");
            System.out.println("  |       PAC-MAN      |   |");
            System.out.println("  |   ===============  |   |");
            System.out.println("   |  |             |   |  |");
            System.out.println("   |  |             |   |  |");
            System.out.println("   |  |   YOU WIN   |   |  |");
            System.out.println("   |  |     :)      |   |  |");
            System.out.println("   |  |             |   |  |");
            System.out.println("   |  ===============   |  |");
            System.out.println("  / _ _ _ _ _ _ _ _ _  /   |");
            System.out.println(" |                     |   |");
            System.out.println(" |         :V          |   |");
            System.out.println(" |                     |  /");
            System.out.println(" |_____________________|/");
            System.out.println();
        } else if (state == 1 && Objects.equals(boardType, "B")){
            System.out.println("      _____________________________");
            System.out.println("     /                            /|");
            System.out.println("   /____________________________/  |");
            System.out.println("  |           PAC-MAN          |   |");
            System.out.println("  |   =======================  |   |");
            System.out.println("   |  |                     |   |  |");
            System.out.println("   |  |                     |   |  |");
            System.out.println("   |  |                     |   |  |");
            System.out.println("   |  |                     |   |  |");
            System.out.println("   |  |      YOU LOSE       |   |  |");
            System.out.println("   |  |         :(          |   |  |");
            System.out.println("   |  |                     |   |  |");
            System.out.println("   |  |                     |   |  |");
            System.out.println("   |  |                     |   |  |");
            System.out.println("   |  |                     |   |  |");
            System.out.println("   |  =======================   |  |");
            System.out.println("  / _ _ _ _ _ _ _ _ _ _ _ _ _  /   |");
            System.out.println(" |                             |   |");
            System.out.println(" |                             |   |");
            System.out.println(" |             :V              |   |");
            System.out.println(" |                             |  /");
            System.out.println(" |_____________________________|/");
            System.out.println();
        } else if (state == 2 && Objects.equals(boardType, "B")){
            System.out.println("      _____________________________");
            System.out.println("     /                            /|");
            System.out.println("   /____________________________/  |");
            System.out.println("  |           PAC-MAN          |   |");
            System.out.println("  |   =======================  |   |");
            System.out.println("   |  |                     |   |  |");
            System.out.println("   |  |                     |   |  |");
            System.out.println("   |  |                     |   |  |");
            System.out.println("   |  |                     |   |  |");
            System.out.println("   |  |       YOU WIN       |   |  |");
            System.out.println("   |  |         :)          |   |  |");
            System.out.println("   |  |                     |   |  |");
            System.out.println("   |  |                     |   |  |");
            System.out.println("   |  |                     |   |  |");
            System.out.println("   |  |                     |   |  |");
            System.out.println("   |  =======================   |  |");
            System.out.println("  / _ _ _ _ _ _ _ _ _ _ _ _ _  /   |");
            System.out.println(" |                             |   |");
            System.out.println(" |                             |   |");
            System.out.println(" |             :V              |   |");
            System.out.println(" |                             |  /");
            System.out.println(" |_____________________________|/");
            System.out.println();
        }
    }
    public static void clean() {
        try {
            new ProcessBuilder("cmd", "/c", "cls").inheritIO().start().waitFor();
        } catch (Exception e) {
            System.out.println("No se pudo limpiar la pantalla.");
        }
    }
}
