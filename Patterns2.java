public class Patterns2 {
    public static void main(String[]args){
        int n=4;
        for(int i=1; i<=n; i++){
            //spaces 
            for (int j=1; j<=n-i; j++){
                System.out.print(" ");
            }
            //numbers 
            for(int j=1; j<=2*i-1; j++){
                System.out.print("*");
            }

            //seccond half
            for (int j=n-i; j<=1; j--){
                System.out.print(" ");
            }
            //numbers 
            for(int j=1; j<=2*i-1; j++){
                System.out.print("*");
            }
        }
    }
    
}
