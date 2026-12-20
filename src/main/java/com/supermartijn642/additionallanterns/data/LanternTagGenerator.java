package com.supermartijn642.additionallanterns.data;

import com.supermartijn642.additionallanterns.LanternColor;
import com.supermartijn642.additionallanterns.LanternMaterial;
import com.supermartijn642.core.generator.ResourceCache;
import com.supermartijn642.core.generator.TagGenerator;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;

/**
 * Created 8/5/2021 by SuperMartijn642
 */
public class LanternTagGenerator extends TagGenerator {

    public LanternTagGenerator(ResourceCache cache){
        super("additionallanterns", cache);
    }

    @Override
    public void generate(){
        // Mineable tags
        for(LanternMaterial material : LanternMaterial.MATERIALS){
            this.blockMineableWithPickaxe().add(material.getLanternBlock());
            if(material.canBeColored){
                for(LanternColor color : LanternColor.values())
                    this.blockMineableWithPickaxe().add(material.getLanternBlock(color));
            }
            if(material.hasChains)
                this.blockMineableWithPickaxe().add(material.getChainBlock());
        }

        // Vanilla and convention tags
        TagBuilder<Block> lanternBlocks = this.blockTag("minecraft", "lanterns");
        TagBuilder<Item> lanternItems = this.itemTag("minecraft", "lanterns");
        TagBuilder<Block> chainBlocks = this.blockTag("minecraft", "chains");
        TagBuilder<Item> chainItems = this.itemTag("minecraft", "chains");
        TagBuilder<Block> commonChainBlocks = this.blockTag("c", "chains");
        TagBuilder<Item> commonChainItems = this.itemTag("c", "chains");
        for(LanternMaterial material : LanternMaterial.MATERIALS){
            lanternBlocks.add(material.getLanternBlock());
            lanternItems.add(material.getLanternBlock().asItem());
            if(material.canBeColored){
                for(LanternColor color : LanternColor.values()){
                    lanternBlocks.add(material.getLanternBlock(color));
                    lanternItems.add(material.getLanternBlock(color).asItem());
                }
            }
            if(material.hasChains){
                chainBlocks.add(material.getChainBlock());
                chainItems.add(material.getChainBlock().asItem());
                commonChainBlocks.add(material.getChainBlock());
                commonChainItems.add(material.getChainBlock().asItem());
            }
        }

        // Tags for recipes
        for(LanternMaterial material : LanternMaterial.MATERIALS)
            if(material.canBeColored)
                this.addMaterialTag(material);

        // Compatibility tags for Dynamic Lights mod
        for(LanternMaterial material : LanternMaterial.MATERIALS){
            if(!material.isVanilla || material.lightLevel != 15)
                this.itemTag("dynamiclights", "light_level/" + material.lightLevel).add(material.getLanternBlock().asItem());
            if(material.canBeColored){
                for(LanternColor color : LanternColor.values())
                    this.itemTag("dynamiclights", "light_level/" + material.lightLevel).add(material.getLanternBlock(color).asItem());
            }
        }
    }

    private void addMaterialTag(LanternMaterial material){
        TagBuilder<Item> tag = this.itemTag(material.getSuffix() + "_lanterns");
        tag.add(material.getLanternBlock().asItem());
        if(material.canBeColored){
            for(LanternColor color : LanternColor.values())
                tag.add(material.getLanternBlock(color).asItem());
        }
    }
}
