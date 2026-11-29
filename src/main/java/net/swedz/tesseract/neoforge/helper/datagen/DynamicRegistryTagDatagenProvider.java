package net.swedz.tesseract.neoforge.helper.datagen;

import net.minecraft.core.HolderLookup;
import net.minecraft.core.Registry;
import net.minecraft.data.PackOutput;
import net.minecraft.data.tags.IntrinsicHolderTagsProvider;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.common.data.ExistingFileHelper;

import java.util.concurrent.CompletableFuture;
import java.util.function.Function;

public abstract class DynamicRegistryTagDatagenProvider<T> extends IntrinsicHolderTagsProvider<T>
{
	public DynamicRegistryTagDatagenProvider(
			PackOutput output,
			ResourceKey<? extends Registry<T>> registryKey,
			CompletableFuture<HolderLookup.Provider> lookupProvider,
			Function<T, String> nameExtractor,
			String modId,
			ExistingFileHelper existingFileHelper
	)
	{
		super(
				output,
				registryKey,
				lookupProvider,
				(object) -> ResourceKey.create(
						registryKey,
						ResourceLocation.fromNamespaceAndPath(
								modId,
								nameExtractor.apply(object)
						)
				),
				modId,
				existingFileHelper
		);
	}
}