package com.supermartijn642.additionallanterns.data;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.supermartijn642.additionallanterns.LanternBlock;
import com.supermartijn642.additionallanterns.LanternColor;
import com.supermartijn642.additionallanterns.LanternMaterial;
import com.supermartijn642.core.generator.ResourceCache;
import com.supermartijn642.core.generator.ResourceGenerator;
import com.supermartijn642.core.generator.ResourceType;
import com.supermartijn642.core.registry.Registries;
import net.minecraft.world.level.block.Block;

import java.util.EnumMap;
import java.util.Map;

public class LanternSparkProviderGenerator extends ResourceGenerator {

    private final JsonArray uncoloredStates = new JsonArray();
    private final Map<LanternColor,JsonArray> coloredStates = new EnumMap<>(LanternColor.class);

    public LanternSparkProviderGenerator(ResourceCache cache){
        super("additionallanterns", cache);
    }

    @Override
    public void generate(){
        for(LanternMaterial material : LanternMaterial.MATERIALS){
            addStates(this.uncoloredStates, material.getLanternBlock());
            if(material.canBeColored){
                for(LanternColor color : LanternColor.values())
                    addStates(this.coloredStates.computeIfAbsent(color, c -> new JsonArray()), material.getLanternBlock(color));
            }
        }

        this.cache.trackToBeGeneratedResource(ResourceType.ASSET, "additionallanterns", "subtle_effects/spark_providers", "lanterns", ".json");
        for(LanternColor color : this.coloredStates.keySet())
            this.cache.trackToBeGeneratedResource(ResourceType.ASSET, "additionallanterns", "subtle_effects/spark_providers", color.getSuffix() + "_lanterns", ".json");
    }

    private static void addStates(JsonArray states, Block block){
        String id = Registries.BLOCKS.getIdentifier(block).toString();
        states.add(createState(id, true, false));
        states.add(createState(id, false, true));
    }

    private static JsonObject createState(String id, boolean on, boolean redstone){
        JsonObject properties = new JsonObject();
        properties.addProperty(LanternBlock.ON.getName(), Boolean.toString(on));
        properties.addProperty(LanternBlock.REDSTONE.getName(), Boolean.toString(redstone));
        JsonObject state = new JsonObject();
        state.addProperty("name", id);
        state.add("properties", properties);
        return state;
    }

    private static JsonObject createFile(JsonArray states, LanternColor color){
        JsonObject options = new JsonObject();
        options.addProperty("preset", "lantern");
        if(color != null){
            JsonObject colorProvider = new JsonObject();
            colorProvider.addProperty("type", "subtle_effects:constant");
            colorProvider.addProperty("color", color.sparkColor);
            options.add("color", colorProvider);
        }
        JsonObject json = new JsonObject();
        json.add("states", states);
        json.add("options", options);
        return json;
    }

    @Override
    public void save(){
        this.cache.saveJsonResource(ResourceType.ASSET, createFile(this.uncoloredStates, null), "additionallanterns", "subtle_effects/spark_providers", "lanterns");
        for(Map.Entry<LanternColor,JsonArray> entry : this.coloredStates.entrySet())
            this.cache.saveJsonResource(ResourceType.ASSET, createFile(entry.getValue(), entry.getKey()), "additionallanterns", "subtle_effects/spark_providers", entry.getKey().getSuffix() + "_lanterns");
    }

    @Override
    public String getName(){
        return this.modName + " Spark Provider Generator";
    }
}
