package pokedex;
import com.google.gson.*;
import java.net.*; import java.net.http.*; import java.time.*; import java.util.*; import java.util.concurrent.*; import java.awt.image.BufferedImage; import javax.imageio.ImageIO;
public class PokemonAPI {
 static final String BASE="https://pokeapi.co/api/v2/";
 static final HttpClient CLIENT=HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(10)).build();
 static final Map<String,JsonObject> CACHE=new ConcurrentHashMap<>();
 static final Map<String,BufferedImage> IMAGES=new ConcurrentHashMap<>();
 static final Set<String> ULTRA=Set.of("nihilego","buzzwole","pheromosa","xurkitree","celesteela","kartana","guzzlord","poipole","naganadel","stakataka","blacephalon");
 static JsonObject json(String url)throws Exception {if(!url.startsWith("https://"))url=BASE+url; var old=CACHE.get(url);if(old!=null)return old;var r=CLIENT.send(HttpRequest.newBuilder(URI.create(url)).timeout(Duration.ofSeconds(20)).build(),HttpResponse.BodyHandlers.ofString());if(r.statusCode()!=200)throw new java.io.IOException("HTTP "+r.statusCode());var j=JsonParser.parseString(r.body()).getAsJsonObject();CACHE.put(url,j);return j;}
 static String s(JsonObject j,String k){var v=j.get(k);return v==null||v.isJsonNull()?"":v.getAsString();}
 static List<String> names(JsonArray a,String key){List<String> out=new ArrayList<>();for(var e:a)out.add(s(e.getAsJsonObject().getAsJsonObject(key),"name"));return out;}
 public static Pokemon buscar(String nome)throws Exception {var j=json("pokemon/"+URLEncoder.encode(nome.trim().toLowerCase(Locale.ROOT),java.nio.charset.StandardCharsets.UTF_8));var stats=new LinkedHashMap<String,Integer>();for(var e:j.getAsJsonArray("stats")){var x=e.getAsJsonObject();stats.put(s(x.getAsJsonObject("stat"),"name"),x.get("base_stat").getAsInt());}var sprites=j.getAsJsonObject("sprites");var art=sprites.getAsJsonObject("other").getAsJsonObject("official-artwork");String img=s(art,"front_default"), shiny=s(art,"front_shiny");return new Pokemon(j.get("id").getAsInt(),s(j,"name"),j.get("height").getAsInt(),j.get("weight").getAsInt(),names(j.getAsJsonArray("types"),"type"),names(j.getAsJsonArray("abilities"),"ability"),stats,img.isEmpty()?s(sprites,"front_default"):img,shiny.isEmpty()?s(sprites,"front_shiny"):shiny,s(j.getAsJsonObject("species"),"url"));}
 record Entry(String name,int id){} 
 static List<Entry> list(String endpoint)throws Exception{List<Entry> out=new ArrayList<>();String next=endpoint;while(!next.isEmpty()){var j=json(next);for(var e:j.getAsJsonArray("results")){var x=e.getAsJsonObject();String[] parts=s(x,"url").split("/");out.add(new Entry(s(x,"name"),Integer.parseInt(parts[parts.length-1])));}next=s(j,"next");}return out;}
 static String classification(JsonObject species){String n=s(species,"name");if(ULTRA.contains(n))return "Ultra Beast";if(species.get("is_mythical").getAsBoolean())return "Mítico";if(species.get("is_legendary").getAsBoolean())return "Lendário";return "Comum";}
 static BufferedImage image(String url)throws Exception{if(url.isBlank())return null;var old=IMAGES.get(url);if(old!=null)return old;var r=CLIENT.send(HttpRequest.newBuilder(URI.create(url)).timeout(Duration.ofSeconds(15)).build(),HttpResponse.BodyHandlers.ofByteArray());if(r.statusCode()!=200)return null;var img=ImageIO.read(new java.io.ByteArrayInputStream(r.body()));if(img!=null)IMAGES.put(url,img);return img;}
 static String description(JsonObject j){String fallback="Descrição indisponível";for(var e:j.getAsJsonArray("flavor_text_entries")){var x=e.getAsJsonObject();String lang=s(x.getAsJsonObject("language"),"name"),t=s(x,"flavor_text").replaceAll("\\s+"," ");if(lang.equals("pt")||lang.equals("pt-br"))return t;if(lang.equals("en"))fallback=t;}return fallback;}
 static void evolution(JsonObject node,List<String> out){out.add(s(node.getAsJsonObject("species"),"name"));for(var e:node.getAsJsonArray("evolves_to"))evolution(e.getAsJsonObject(),out);}
 static Map<String,Double> defense(List<String> types)throws Exception{Map<String,Double> out=new TreeMap<>();for(String t:types){var d=json("type/"+t).getAsJsonObject("damage_relations");for(String k:List.of("double_damage_from","half_damage_from","no_damage_from")){double m=k.startsWith("double")?2:k.startsWith("half")?.5:0;for(var e:d.getAsJsonArray(k))out.merge(s(e.getAsJsonObject(),"name"),m,(a,b)->a*b);}}return out;}
 static String offense(List<String> types)throws Exception{Set<String> out=new TreeSet<>();for(String t:types)for(var e:json("type/"+t).getAsJsonObject("damage_relations").getAsJsonArray("double_damage_to"))out.add(s(e.getAsJsonObject(),"name"));return String.join(", ",out);}
 static String encounters(int id)throws Exception {
  var r=CLIENT.send(HttpRequest.newBuilder(URI.create(BASE+"pokemon/"+id+"/encounters")).timeout(Duration.ofSeconds(20)).build(),HttpResponse.BodyHandlers.ofString());
  if(r.statusCode()!=200)return "Indisponível";
  var a=JsonParser.parseString(r.body()).getAsJsonArray();
  int best=-1; JsonObject location=null;
  for(var e:a){var x=e.getAsJsonObject();for(var v:x.getAsJsonArray("version_details")){
   int chance=v.getAsJsonObject().get("max_chance").getAsInt();
   if(chance>best){best=chance;location=x.getAsJsonObject("location_area");}
  }}
  if(location==null)return "Localização desconhecida";
  String name=s(location,"name");
  if(name.startsWith("cerulean-cave"))return "Caverna de Cerulean";
  try {var area=json(s(location,"url"));var place=json(s(area.getAsJsonObject("location"),"url"));
   for(var e:place.getAsJsonArray("names")){var n=e.getAsJsonObject();String lang=s(n.getAsJsonObject("language"),"name");if(lang.equals("pt")||lang.equals("pt-br"))return s(n,"name");}
   for(var e:place.getAsJsonArray("names")){var n=e.getAsJsonObject();if(s(n.getAsJsonObject("language"),"name").equals("en"))return s(n,"name");}
  }catch(Exception ignored){}
  return name.replace('-', ' ');
 }
}
