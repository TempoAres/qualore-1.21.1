"""Generate version-specific Java sources against Yarn or Mojang names."""
from pathlib import Path
import re

HERE = Path(__file__).resolve().parent
MAIN = HERE.parent / 'src/main'
BASE = dict(prismarine='prismarine_bricks', deepslate_tile='deepslate_tiles',
            purpur='purpur_block', quartz='quartz_block', smooth_quartz='smooth_quartz',
            nether_brick='nether_bricks', red_nether_brick='red_nether_bricks',
            prismarine_brick='prismarine_bricks')


def catalog(version):
    src = MAIN / 'java/net/tempo/qualore/block/QualoreBlocks.java'
    ids = dict(re.findall(r'public static final Block (\w+) = registerBlock\("(\w+)"', src.read_text()))
    group = MAIN / 'java/net/tempo/qualore/item/QualoreItemGroups.java'
    order = re.findall(r'entries.add\(QualoreBlocks\.(\w+)\);', group.read_text())
    assert len(set(order)) == len(order) == len(ids) == 37
    blocks = {}
    for key in order:
        name = ids[key]
        base = re.sub('_(fence_gate|fence|slab|stairs|wall|trapdoor)$', '', name)
        if version.startswith('1.16.') and ('deepslate' in name or base == 'tuff'):
            continue
        blocks[name] = BASE.get(base, base)
    return blocks


def generate(folder):
    version = folder.name
    v = tuple(map(int, version.split('.')))
    blocks = catalog(version)
    fields = dict(BLOCKS='\n'.join(f'        add("{k}", Blocks.{b.upper()});' for k,b in blocks.items()),
                  ICON=str(list(blocks).index('quartz_wall')))
    out = folder / 'src'
    out.mkdir(exist_ok=True)

    def write(template, name):
        s = (HERE / (template + '.java.in')).read_text()
        for key, value in fields.items():
            s = s.replace('@' + key + '@', value)
        assert not re.findall('@[A-Z_]+@', s)
        (out / (name + '.java')).write_text(s)

    if v >= (26,):
        new = v >= (26,4)
        fields.update(SOUND_IMPORT='import net.minecraft.world.level.block.sounds.BlockSoundSets;' if new else '',
                      SOUNDS='BlockSoundSets' if new else 'SoundType',
                      SOUND_METHOD='blockSoundSet' if new else 'soundType',
                      TRAP_SOUND='BlockSoundSets.STONE' if new else 'base.defaultBlockState().getSoundType()',
                      TYPE_ID='' if new else 'name', ITEM_PATH='world.item', BLOCK_PATH='world.level.block.state',
                      AXE='((ItemStack)(Object)this).is(net.minecraft.tags.ItemTags.AXES)',
                      SPEED='getDestroySpeed', SUITABLE='isCorrectToolForDrops')
        write('Modern','Qualore')
    else:
        yarn(folder, v, fields, write)
    if v >= (1,17):
        write('GateMining','GateMining')
    return blocks


def yarn(folder, v, fields, write):
    legacy = v < (1,19,4)
    keyed = v >= (1,21,4)
    late = v >= (1,20,4)
    layer = v >= (1,21,8)
    oldtab = v == (1,19,4)
    imports = 'import net.minecraft.util.registry.Registry;'
    gate = hatch = 'settings'
    group = legacy_group = ''
    item = '.group(ItemGroup.BUILDING_BLOCKS)' if legacy else ''
    if legacy:
        legacy_group = '''        net.fabricmc.fabric.api.client.itemgroup.FabricItemGroupBuilder
                .create(Qualore.id("qualore"))
                .icon(() -> new net.minecraft.item.ItemStack(Qualore.blocks.get(@ICON@)))
                .appendItems(list -> Qualore.blocks.forEach(b -> list.add(new net.minecraft.item.ItemStack(b))))
                .build();'''.replace('@ICON@',str(fields['ICON']))
    else:
        imports = '''import net.minecraft.registry.*;
import net.minecraft.text.Text;
import net.minecraft.sound.SoundEvents;
import net.minecraft.sound.BlockSoundGroup;
import net.fabricmc.fabric.api.itemgroup.v1.*;
import net.fabricmc.fabric.api.object.builder.v1.block.type.*;'''
        material = 'COPPER' if v >= (1,20,4) else 'IRON'
        wood = f'''new WoodTypeBuilder().soundGroup(BlockSoundGroup.NETHER_BRICKS)
                    .fenceGateOpenSound(SoundEvents.BLOCK_{material}_DOOR_OPEN)
                    .fenceGateCloseSound(SoundEvents.BLOCK_{material}_DOOR_CLOSE)
                    .build(id("nether_brick"), BlockSetType.STONE)'''
        stone = f'''BlockSetTypeBuilder.copyOf(BlockSetType.OAK)
                    .soundGroup(base.getDefaultState().getSoundGroup())
                    .trapdoorOpenSound(SoundEvents.BLOCK_{material}_TRAPDOOR_OPEN)
                    .trapdoorCloseSound(SoundEvents.BLOCK_{material}_TRAPDOOR_CLOSE)
                    .build(id(path))'''
        gate = wood + ', settings' if late else 'settings, ' + wood
        hatch = stone + ', settings' if late else 'settings, ' + stone
        item = '.registryKey(RegistryKey.of(RegistryKeys.ITEM, name)).useBlockPrefixedTranslationKey()' if keyed else ''
        builder = 'FabricItemGroup.builder(id("qualore"))' if oldtab else 'Registry.register(Registries.ITEM_GROUP, id("qualore"), FabricItemGroup.builder()'
        group = f'''        {builder}
                .displayName(Text.translatable("itemgroup.qualore.Qualore"))
                .icon(() -> blocks.get({fields["ICON"]}).asItem().getDefaultStack())
                .build(){"" if oldtab else ")"};
        for (Identifier tab : new Identifier[] {{id("qualore"), {"new Identifier" if v < (1,21) else "Identifier.of"}("minecraft", "building_blocks")}}) {{
            ItemGroupEvents.modifyEntriesEvent({"tab" if oldtab else "RegistryKey.of(RegistryKeys.ITEM_GROUP, tab)"})
                    .register(entries -> blocks.forEach(block -> entries.add(block)));
        }}'''
    fields.update(IMPORTS=imports,REG='Registry' if legacy else 'Registries',
                  BLOCK_KEY='.registryKey(RegistryKey.of(RegistryKeys.BLOCK, name))' if keyed else '',
                  ITEM_KEY=item,GROUP=group,GATE=gate,HATCH=hatch,
                  ID=('Identifier.of' if v >= (1,21) else 'new Identifier')+'("qualore", path)',
                  LAYER_API='client.rendering.v1' if layer else 'blockrenderlayer.v1',
                  LAYER='BlockRenderLayerMap.putBlock(block, BlockRenderLayer.CUTOUT)' if layer else
                        'BlockRenderLayerMap.INSTANCE.putBlock(block, RenderLayer.getCutout())',
                  LEGACY_GROUP=legacy_group,ITEM_PATH='item',BLOCK_PATH='block',
                  AXE='((ItemStack)(Object)this).getItem() instanceof net.minecraft.item.AxeItem' if legacy else
                      '((ItemStack)(Object)this).isIn(net.minecraft.registry.tag.ItemTags.AXES)',
                  SPEED='method_7924',SUITABLE='method_7951')
    write('Yarn','Qualore')
    write('Client','Client')
