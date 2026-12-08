import java.util.ArrayList;
import java.util.List;

public class Backtracking{
    boolean[] r = new boolean[10];
    boolean[] c = new boolean[10];
    boolean[] d1 = new boolean[20];
    boolean[] d2 = new boolean[20];
    List<String> v;
    List<List<String>> ans;

    public void backtrack(int n , int column){

        if(column >= n) {
            ans.add(new ArrayList<>(v));
            return;
        }

        for(int i=0;i<n;i++) {

            if(
                !r[i] 
                && !c[column] 
                && !d1[i+column] 
                && !d2[i-column+n-1]
            ){
                r[i] = c[column] = d1[i+column] = d2[i-column+n-1] = true;
                char[] row = v.get(i).toCharArray();
                row[column] = 'Q';
                v.set(i, new String(row));
                backtrack(n , column+1);
                r[i] = c[column] = d1[i+column] = d2[i-column+n-1] = false;
                row[column] = '.';
                v.set(i, new String(row));
            }

        }
    }//backtrack()

    public List<List<String>> solveNQueens(int n) {
        ans = new ArrayList<>();
        v = new ArrayList<>();
        for (int i = 0; i < n; i++) {
            v.add(".".repeat(n));
        }
        r = new boolean[n];
        c = new boolean[n];
        d1 = new boolean[2*n-1];
        d2 = new boolean[2*n-1];
        backtrack(n , 0);
        return ans;
    }//solveNQueens()

}//class Backtracking