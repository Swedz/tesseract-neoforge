package net.swedz.tesseract.neoforge.helper.datagen;

import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.data.worldgen.BootstrapContext;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;

public abstract class DynamicRegistryDataProvider<T>
{
	protected final BootstrapContext<T>      context;
	protected final String                   modId;
	protected final ResourceKey<Registry<T>> key;
	
	public DynamicRegistryDataProvider(
			BootstrapContext<T> context,
			String modId,
			ResourceKey<Registry<T>> key
	)
	{
		this.context = context;
		this.modId = modId;
		this.key = key;
	}
	
	protected final Holder<T> add(
			String name,
			T object
	)
	{
		return context.register(ResourceKey.create(key, Identifier.fromNamespaceAndPath(modId, name)), object);
	}
	
	public abstract void run();
}
