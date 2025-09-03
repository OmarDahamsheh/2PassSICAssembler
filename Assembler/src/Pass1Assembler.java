import java.io.*;
import java.util.HashMap;

import static java.lang.Math.ceil;

public class Pass1Assembler {
    public HashMap<String, Integer> SYMTAB = new HashMap<>();
    private HashMap<String, Integer> OPTAB = new HashMap<>();
    private int LOCCTR = 0;
    private int startingAdd = 0;
    protected int progLength=0;

    public Pass1Assembler() {
        initializeOPTAB();
    }

    private void initializeOPTAB() {
        OPTAB.put("ADD", 0x18);
        OPTAB.put("ADDF", 0x58);
        OPTAB.put("ADDR", 0x90);
        OPTAB.put("AND", 0x40);
        OPTAB.put("CLEAR", 0xB4);
        OPTAB.put("COMP", 0x28);
        OPTAB.put("COMPF", 0x88);
        OPTAB.put("COMPR", 0xA0);
        OPTAB.put("DIV", 0x24);
        OPTAB.put("DIVF", 0x64);
        OPTAB.put("DIVR", 0x9C);
        OPTAB.put("FIX", 0xC4);
        OPTAB.put("FLOAT", 0xC0);
        OPTAB.put("HIO", 0xF4);
        OPTAB.put("J", 0x3C);
        OPTAB.put("JEQ", 0x30);
        OPTAB.put("JGT", 0x34);
        OPTAB.put("JLT", 0x38);
        OPTAB.put("JSUB", 0x48);
        OPTAB.put("LDA", 0x00);
        OPTAB.put("LDB", 0x68);
        OPTAB.put("LDCH", 0x50);
        OPTAB.put("LDF", 0x70);
        OPTAB.put("LDL", 0x08);
        OPTAB.put("LDS", 0x6C);
        OPTAB.put("LDT", 0x74);
        OPTAB.put("LDX", 0x04);
        OPTAB.put("LPS", 0xD0);
        OPTAB.put("MUL", 0x20);

// From second image
        OPTAB.put("MULF", 0x60);
        OPTAB.put("MULR", 0x98);
        OPTAB.put("NORM", 0xC8);
        OPTAB.put("OR", 0x44);
        OPTAB.put("RD", 0xD8);
        OPTAB.put("RMO", 0xAC);
        OPTAB.put("RSUB", 0x4C);
        OPTAB.put("SHIFTL", 0xA4);
        OPTAB.put("SHIFTR", 0xA8);
        OPTAB.put("SIO", 0xF0);
        OPTAB.put("SSK", 0xEC);
        OPTAB.put("STA", 0x0C);
        OPTAB.put("STB", 0x78);
        OPTAB.put("STCH", 0x54);
        OPTAB.put("STF", 0x80);
        OPTAB.put("STI", 0xD4);
        OPTAB.put("STL", 0x14);
        OPTAB.put("STS", 0x7C);
        OPTAB.put("STSW", 0xE8);
        OPTAB.put("STT", 0x84);
        OPTAB.put("STX", 0x10);
        OPTAB.put("SUB", 0x1C);
        OPTAB.put("SUBF", 0x5C);


// From third image
        OPTAB.put("SUBROUTINE", 0x94);
        OPTAB.put("SVC", 0xB0);
        OPTAB.put("TD", 0xE0);
        OPTAB.put("TIO", 0xF8);
        OPTAB.put("TIX", 0x2C);
        OPTAB.put("TIXR", 0xB8);
        OPTAB.put("WD", 0xDC);
    }

    public void ExecutePass1(String inputFile, String intermediateFile,String symbolTableFile)  {
        try(BufferedReader reader = new BufferedReader(new FileReader(inputFile));
        BufferedWriter intermediateWriter = new BufferedWriter(new FileWriter(intermediateFile));
        BufferedWriter symbolWriter=new BufferedWriter(new FileWriter(symbolTableFile));){

        String line = reader.readLine(); //read first input line **

        if (line != null) {
            line = line.trim();
            String[] parts = line.split("\\s+");

            if (parts.length > 1 && parts[1].equals("START")) {
                startingAdd = Integer.parseInt(parts[2]); //parse the operand for START from HEXA to DECIMAL. **
                LOCCTR = startingAdd;
                intermediateWriter.write(String.format("%04X %s\n", LOCCTR, line));
                line = reader.readLine();
            } else {
                LOCCTR = 0;
            }
        }
        String label = "";
        String opcode= "";
        String operand = "";
        String [] parts=line.split("\\s+");

        if(parts.length==1){
            opcode=parts[0];
        }else if(parts.length==2){
            if(OPTAB.containsKey(parts[0])){
                opcode=parts[0];
                operand=parts[1];
            }else{
                label=parts[0];
                opcode=parts[1];
            }
        }else if(parts.length==3){
            label=parts[0];
            opcode=parts[1];
            operand=parts[2];
        }

         boolean state=false;
        while (!opcode.equals("END")) {
        if(state){
            state=false;
            continue;
        }

        if (line==null)continue;
            line = line.trim();

            if (!(line.isEmpty() || line.startsWith("."))) { //Skip empty lines and comments

                if(!label.isEmpty()){ //if there is a symbol in the LABEL field. **
                    if (SYMTAB.containsKey(label)) {
                        System.err.println("Duplicate symbol");
                    } else {
                        SYMTAB.put(label, LOCCTR);
                        symbolWriter.write(String.format("%s %04X\n", label, LOCCTR));
                    }
                }

                intermediateWriter.write(String.format("%04X %s\n", LOCCTR, line));

                if (OPTAB.containsKey(opcode)) {
                    LOCCTR += 3;
                } else if (opcode.equals("WORD")) {
                    LOCCTR += 3;
                } else if (opcode.equals("RESW")) {
                    LOCCTR += 3 * Integer.parseInt(operand);
                } else if (opcode.equals("RESB")) {
                    LOCCTR += Integer.parseInt(operand);
                } else if (opcode.equals("BYTE")) {
                    if (operand.startsWith("C")) LOCCTR += operand.length() - 3;
                    else if (operand.startsWith("X")) LOCCTR += (int) ceil((operand.length() - 3) / 2.0);
                    else System.err.println("not a correct BYTE defention");
                } else {
                    System.out.println(opcode);
                    System.err.println("Invalid operation code "+opcode);
                }
            }
//            intermediateWriter.write(String.format("%04X %s\n", LOCCTR, line));
            line = reader.readLine();

            if(line==null){
                state=true;
            }
            if(line!=null)
            parts=line.split("\\s+");
             label ="";
             opcode="";
             operand ="";
            if(parts.length==1){
                opcode=parts[0];
            }else if(parts.length==2){
                if(OPTAB.containsKey(parts[0])){
                    opcode=parts[0];
                    operand=parts[1];
                }else{
                    label=parts[0];
                    opcode=parts[1];
                }
            }else if(parts.length==3){
                label=parts[0];
                opcode=parts[1];
                operand=parts[2];
            }
        }
        intermediateWriter.write(String.format("%04X %s\n", LOCCTR, line));
        progLength=LOCCTR-startingAdd;

        }catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

//    private void writeSymbolTable(String filename) throws IOException {
//        BufferedWriter writer = new BufferedWriter(new FileWriter(filename));
//
//        for (Map.Entry<String, Integer> entry : SYMTAB.entrySet()) {
//            writer.write(String.format("%s\t%04X\n", entry.getKey(), entry.getValue()));
//        }
//
//        writer.close();
//    }

    private void printSummary(int progLength) {
        System.out.println("Pass 1 Summary");
        System.out.println("--------------");
        System.out.printf("Starting Address: %04X\n", startingAdd);
        System.out.printf("Program Length: %d bytes\n", progLength);
        System.out.printf("Symbols Defined: %d\n", SYMTAB.size());

//        if (!errorList.isEmpty()) {
//            System.out.println("\nErrors Found:");
//            for (String error : errorList) {
//                System.out.println(error);
//            }
//        } else {
//            System.out.println("\nNo errors detected.");
//        }
    }
}

//javac Pass1Assembler.java
//java Pass1Assembler Pass1Input.txt intermediate_file.lst