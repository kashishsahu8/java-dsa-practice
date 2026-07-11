import java.util.*;

public class Conditions{
    public static void main(String[]args){
        Scanner sc = new Scanner(System.in);
        // int a = sc.nextInt();
        // int b = sc.nextInt();
         
        // if(a==b){
        //     System.out.println("Equal");
        // } else if(a>b){
        //     System.out.println("a is greater");
        // } else {
        //     System.out.println("a is lesser");
        // }


        //switch case
        int button = sc.nextInt();
         switch(button) {
            case 1: System.out.println("hello");
            break;
            case 2: System.out.println("namste");
            break;
            case 3: System.out.println("bonjour");
            break;
            case 4: System.out.println("invalid");
            break;
         }
       
        

    }
    
}
