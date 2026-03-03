import java.util.ArrayList;
import java.util.List;

public class Sum extends Node {

    List<Node> args = new ArrayList<>();

    Sum(){}

    Sum(Node n1, Node n2){
        args.add(n1);
        args.add(n2);
    }


    Sum add(Node n){
        args.add(n);
        return this;
    }

    Sum add(double c){
        args.add(new Constant(c));
        return this;
    }

    Sum add(double c, Node n) {
        Node mul = new Prod(c,n);
        args.add(mul);
        return this;
    }

    @Override
    double evaluate() {
        double result = 0;
        for (Node n : args) {
            result += n.evaluate();
        }
        return sign * result;
    }


    int getArgumentsCount(){return args.size();}

    @Override
    public String toString() {
        StringBuilder b = new StringBuilder();

        if (sign < 0) b.append("-(");

        for (int i = 0; i < args.size(); i++) {
            Node n = args.get(i);
            String part;

            if (n instanceof Prod) {
                Prod p = (Prod) n;
                if (!p.args.isEmpty() && p.args.get(0) instanceof Constant && p.args.get(0).getSign() < 0) {
                    Constant c = (Constant) p.args.get(0);
                    double val = c.value;
                    String formatted = (val == (int) val) ? Integer.toString((int) val) : Double.toString(val);
                    StringBuilder prodPart = new StringBuilder();
                    prodPart.append("(-").append(formatted).append(")");
                    for (int j = 1; j < p.args.size(); j++) {
                        String argStr = p.args.get(j).toString().replaceAll("\\.0\\b", "");
                        prodPart.append("*").append(argStr);
                    }
                    part = prodPart.toString();
                } else {
                    part = n.toString().replaceAll("\\.0\\b", "");
                }
            } else {
                part = n.toString().replaceAll("\\.0\\b", "");
            }
            if (i > 0) {
                if (n.getSign() < 0) {
                    b.append(" - ");
                    if (part.startsWith("-")) part = part.substring(1);
                    b.append(part);
                } else {
                    b.append(" + ").append(part);
                }
            } else {
                b.append(part);
            }
        }
        if (sign < 0) b.append(")");
        return b.toString();
    }

    @Override
    Node diff(Variable var) {
        Sum r = new Sum();
        for (Node n : args) {
            Node d = n.diff(var);
            if (!d.isZero()) r.add(d);
        }
        if (r.getArgumentsCount() == 0) return new Constant(0);
        if (r.getArgumentsCount() == 1) return r.args.get(0).simplify();
        return r.simplify();
    }



    @Override
    boolean isZero() {
        for (Node n : args) {
            if (!n.isZero()) {
                return false;
            }
        }
        return true;
    }

    @Override
    Node simplify() {
        List<Node> simplified = new ArrayList<>();
        for (Node n : args) {
            Node s = n.simplify();
            if (!s.isZero()) simplified.add(s);
        }

        if (simplified.isEmpty()) return new Constant(0);
        if (simplified.size() == 1) return simplified.get(0);

        Sum r = new Sum();
        for (Node n : simplified) r.add(n);
        return r;
    }

    @Override
    Node expand() {
        Sum r = new Sum();
        for (Node n : args) {
            r.add(n.expand());
        }
        return r.simplify();
    }


}