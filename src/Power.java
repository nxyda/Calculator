import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class Power extends Node {
    double p;
    Node arg;
    Power(Node n,double p){
        arg = n;
        this.p = p;
    }

    @Override
    double evaluate() {
        double argVal = arg.evaluate();
        return Math.pow(argVal,p);
    }


    int getArgumentsCount(){return 1;}


    @Override
    public String toString() {
        StringBuilder b = new StringBuilder();
        if(sign<0)b.append("-");
        int argSign = arg.getSign();
        int cnt = arg.getArgumentsCount();
        boolean useBracket = false;
        if(argSign<0 ||cnt>1)useBracket = true;
        String argString = arg.toString();
        if(useBracket)b.append("(");
        b.append(argString);
        if(useBracket)b.append(")");
        b.append("^");
        b.append(p);
        return b.toString();
    }

    @Override
    Node diff(Variable var) {
        Prod r = new Prod(new Constant(sign * p), new Power(arg, p - 1));
        r.mul(arg.diff(var));
        return r.simplify();
    }


    @Override
    boolean isZero() {
        return arg.isZero() && p > 0;
    }

    @Override
    Node simplify() {
        arg = arg.simplify();

        if (p == 0) return new Constant(1);
        if (p == 1) return arg;
        if (arg.isZero()) return new Constant(0);

        return this;
    }

    @Override
    Node expand() {
        arg = arg.expand();
        if (arg instanceof Sum && p >= 0 && p == (int)p) {
            Sum sumArg = (Sum) arg;
            Node result = new Constant(0);
            int n = (int) p;
            int m = sumArg.args.size();
            List<int[]> tuples = mulTuples(m, n);
            for (int[] a : tuples) {
                double coef = mulCoefficient(a);
                Prod term = new Prod(new Constant(coef));
                for (int i = 0; i < m; i++) {
                    if (a[i] > 0) {
                        term.mul(new Power(sumArg.args.get(i), a[i]));
                    }
                }
                result = ((Sum) result).add(term);
            }
            return result.simplify();
        }
        return this;
    }

    public static List<int[]> mulTuples(int m, int n) {
        List<int[]> result = new ArrayList<>();
        int[] tuple = new int[m];
        genTuples(result, tuple, n, 0);
        return result;
    }

    public static void genTuples(List<int[]> result, int[] tuple, int remaining, int pos) {
        if (pos == tuple.length - 1) {
            tuple[pos] = remaining;
            result.add(tuple.clone());
            return;
        }
        for (int i = 0; i <= remaining; i++) {
            tuple[pos] = i;
            genTuples(result, tuple, remaining - i, pos + 1);
        }
    }

    public static double mulCoefficient(int[] a) {
        int sum = 0;
        for (int x : a) {
            sum += x;
        }
        double res = factorial(sum);
        for (int k : a) {
            res /= factorial(k);
        }
        return res;
    }

    public static double factorial(int n) {
        double res = 1;
        for (int i = 2; i <= n; i++) {
            res *= i;
        }
        return res;
    }

}