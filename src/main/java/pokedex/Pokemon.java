package pokedex;
import java.util.*;
public record Pokemon(int id,String nome,int altura,int peso,List<String> tipos,List<String> habilidades,Map<String,Integer> stats,String imagem,String shiny,String especie) {
 public int getId(){return id;} public String getNome(){return nome;} public int getAltura(){return altura;} public int getPeso(){return peso;}
}
