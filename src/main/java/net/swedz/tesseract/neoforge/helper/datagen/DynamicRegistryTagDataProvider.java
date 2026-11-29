package net.swedz.tesseract.neoforge.helper.datagen;

import net.minecraft.core.HolderLookup;
import net.minecraft.core.Registry;
import net.minecraft.data.PackOutput;
import net.minecraft.data.tags.IntrinsicHolderTagsProvider;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;

import java.util.concurrent.CompletableFuture;
import java.util.function.Function;

public abstract class DynamicRegistryTagDataProvider<T> extends IntrinsicHolderTagsProvider<T>
{
	public DynamicRegistryTagDataProvider(
			PackOutput output,
			ResourceKey<? extends Registry<T>> registryKey,
			CompletableFuture<HolderLookup.Provider> lookupProvider,
			Function<T, String> nameExtractor,
			String modId
	)
	{
		super(
				output,
				registryKey,
				lookupProvider,
				(object) -> ResourceKey.create(
						registryKey,
						Identifier.fromNamespaceAndPath(
								modId,
								nameExtractor.apply(object)
						)
				),
				modId
		);
	}
}
