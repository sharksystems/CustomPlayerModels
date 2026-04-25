package com.tom.cpm.common;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

import net.minecraft.world.biome.Biome;
import com.tom.cpl.block.BiomeHandler;

public class BiomeHandlerImpl extends BiomeHandler<Biome> {
	public static final BiomeHandlerImpl impl = new BiomeHandlerImpl();

	@Override
	public List<com.tom.cpl.block.Biome> listNativeEntries(String tag) {
		Biome b = Arrays.stream(Biome.BIOMES).filter(e -> e.name.equals(tag)).findFirst().orElse(null);
		if (b != null)return Collections.singletonList(wrap(b));
		return Collections.emptyList();
	}

	@Override
	public List<String> listNativeTags() {
		return Collections.emptyList();
	}

	@Override
	public com.tom.cpl.block.Biome emptyObject() {
		return wrap(null);
	}

	@Override
	public boolean isInTag(String tag, Biome state) {
		return getBiomeId(state).equals(tag);
	}

	@Override
	public List<String> listTags(Biome state) {
		return Collections.emptyList();
	}

	@Override
	public List<com.tom.cpl.block.Biome> getAllElements() {
		return Arrays.stream(Biome.BIOMES).map(this::wrap).collect(Collectors.toList());
	}

	@Override
	public boolean equals(Biome a, Biome b) {
		return a == b;
	}

	@Override
	public String getBiomeId(Biome state) {
		return state.name;
	}

	@Override
	public float getTemperature(Biome state) {
		return 0;//state.temperature;
	}

	@Override
	public float getHumidity(Biome state) {
		return 0;//state.rainfall;
	}

	@Override
	public RainType getRainType(Biome state) {
		return state.hasSnow ? RainType.SNOW : state.hasRain ? RainType.RAIN : RainType.NONE;
	}

	@Override
	public boolean isAvailable() {
		return true;
	}
}
