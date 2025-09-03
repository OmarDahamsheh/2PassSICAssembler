import java.io.IOException;

public class main {
    public static void main(String[] args) throws IOException {

        Pass1Assembler pass1 = new Pass1Assembler();
        String inputFile = "C:\\Users\\DELL\\OneDrive\\Desktop\\University\\SP\\Assembler\\src\\Pass1Input.txt";
        pass1.ExecutePass1(inputFile, "intermediate.txt", "symtab.txt");

        Pass2Assembler pass2 = new Pass2Assembler();
        pass2.executePass2("intermediate.txt", "objectFile.txt", "listingFile.txt", pass1.progLength);
    }
}