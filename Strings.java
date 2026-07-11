public class Strings {
    public static void main(String args[]){
        //concatenation
        String firstname= "kashish";
        String lastname= "sahu";
        String fullname= firstname + " " + lastname;
        System.out.println(fullname.length());

        //charAt
        for(int i=0; i<fullname.length(); i++){
            System.out.println(fullname.charAt(i));
        }

        //substrings
        String sentence= "My name is Kashish Sahu";
        String name= sentence.substring(11, sentence.length());
        System.out.println(name);
    }
    
}
