package cz.frostffa.spawnbots;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Location;
import org.bukkit.Statistic;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.PlayerDeathEvent;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.scheduler.BukkitTask;
import java.util.*;

public final class SpawnBotsPlugin extends JavaPlugin implements Listener {
 private final Map<UUID,String> teams=new HashMap<>();
 private final Random random=new Random();
 private BukkitTask task;
 @Override public void onEnable(){saveDefaultConfig();Bukkit.getPluginManager().registerEvents(this,this);if(getConfig().getBoolean("silent-bot-join-leave",true))runCommand("silent",Map.of());schedule();getLogger().info("SpawnBots enabled. Verify VexBot command templates.");}
 @Override public void onDisable(){if(task!=null)task.cancel();}
 private void schedule(){if(task!=null)task.cancel();if(!getConfig().getBoolean("enabled",true))return;long ticks=Math.max(1,getConfig().getLong("interval-minutes",60))*60L*20L;task=Bukkit.getScheduler().runTaskTimer(this,this::spawnOnline,20L,ticks);}
 private void spawnOnline(){for(Player p:Bukkit.getOnlinePlayers())spawnFor(p);}
 private void spawnFor(Player p){
  if(!p.isOnline()||teams.containsKey(p.getUniqueId()))return;
  int kills=p.getStatistic(Statistic.PLAYER_KILLS);if(kills<getConfig().getInt("minimum-player-kills",0))return;
  String d=kills<=getConfig().getInt("kill-thresholds.easy-max",9)?"easy":kills<=getConfig().getInt("kill-thresholds.medium-max",24)?"medium":kills<=getConfig().getInt("kill-thresholds.hard-max",49)?"hard":"expert";
  List<Integer> range=getConfig().getIntegerList("group-sizes."+d);int min=range.size()>0?range.get(0):2,max=range.size()>1?range.get(1):min;int count=min+random.nextInt(Math.max(1,max-min+1));
  String team="sb_"+p.getUniqueId().toString().replace("-","").substring(0,10);Location loc=findSpawn(p);if(loc==null)return;
  Map<String,String> v=new HashMap<>();v.put("team",team);v.put("count",Integer.toString(count));v.put("difficulty",d);v.put("x",Integer.toString(loc.getBlockX()));v.put("y",Integer.toString(loc.getBlockY()));v.put("z",Integer.toString(loc.getBlockZ()));v.put("player",p.getName());v.put("radius",Integer.toString(getConfig().getInt("target-radius",200)));
  boolean ok=runCommand("create-team",v)&&runCommand("set-difficulty",v)&&runCommand("spawn",v)&&runCommand("add-target",v)&&runCommand("surround",v);
  if(ok){teams.put(p.getUniqueId(),team);debug("Spawned "+count+" "+d+" bots for "+p.getName());}else{getLogger().warning("VexBot command dispatch failed for "+p.getName()+"; verify config.yml.");runCommand("delete-team",v);}
 }
 private Location findSpawn(Player p){Location b=p.getLocation();int r=Math.max(4,getConfig().getInt("spawn-radius",12));for(int i=0;i<15;i++){double a=random.nextDouble()*Math.PI*2;int dist=6+random.nextInt(r);int x=b.getBlockX()+(int)Math.round(Math.cos(a)*dist),z=b.getBlockZ()+(int)Math.round(Math.sin(a)*dist),y=b.getWorld().getHighestBlockYAt(x,z)+1;Location l=new Location(b.getWorld(),x+.5,y,z+.5);if(l.getBlock().isPassable()&&l.clone().add(0,1,0).getBlock().isPassable())return l;}return null;}
 private boolean runCommand(String key,Map<String,String> values){String cmd=getConfig().getString("commands."+key);if(cmd==null||cmd.isBlank()){getLogger().warning("Missing commands."+key);return false;}for(var e:values.entrySet())cmd=cmd.replace("{"+e.getKey()+"}",e.getValue());boolean ok=Bukkit.dispatchCommand(Bukkit.getConsoleSender(),cmd);debug("Dispatch "+cmd+" => "+ok);return ok;}
 @EventHandler public void onDeath(PlayerDeathEvent e){if(!getConfig().getBoolean("remove-group-on-target-death",true))return;String team=teams.remove(e.getEntity().getUniqueId());if(team!=null)runCommand("delete-team",Map.of("team",team));}
 @Override public boolean onCommand(CommandSender s,Command c,String label,String[] args){if(!c.getName().equalsIgnoreCase("spawnbots"))return false;if(!s.hasPermission("spawnbots.admin")){s.sendMessage(ChatColor.RED+"No permission.");return true;}String sub=args.length==0?"status":args[0].toLowerCase(Locale.ROOT);switch(sub){case "status"->s.sendMessage(ChatColor.GOLD+"SpawnBots: "+(getConfig().getBoolean("enabled",true)?"enabled":"disabled")+" | tracked groups: "+teams.size());case "now"->{spawnOnline();s.sendMessage(ChatColor.GREEN+"Spawn cycle executed.");}case "reload"->{reloadConfig();schedule();s.sendMessage(ChatColor.GREEN+"Config reloaded.");}case "clear"->{for(String t:new ArrayList<>(teams.values()))runCommand("delete-team",Map.of("team",t));teams.clear();s.sendMessage(ChatColor.GREEN+"Tracked groups cleared.");}default->s.sendMessage(ChatColor.YELLOW+"Usage: /spawnbots <status|now|reload|clear>");}return true;}
 private void debug(String s){if(getConfig().getBoolean("debug",true))getLogger().info("[Debug] "+s);}
}