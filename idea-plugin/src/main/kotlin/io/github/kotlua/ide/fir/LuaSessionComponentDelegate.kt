@file:Suppress("UnstableApiUsage")

package io.github.kotlua.ide.fir

import com.intellij.openapi.diagnostic.logger
import io.github.kotlua.fir.FirLuaSessionFactory
import io.github.kotlua.resolve.LuaDefaultImportsProvider
import org.jetbrains.kotlin.config.CompilerConfiguration
import org.jetbrains.kotlin.fir.FirSession
import org.jetbrains.kotlin.resolve.DefaultImportsProvider

@OptIn(CompilerConfiguration.Internals::class)
object LuaSessionComponentDelegate {

    private val LOG = logger<LuaSessionComponentDelegate>()
    private val emptyContext = FirLuaSessionFactory.Context(CompilerConfiguration())

    @JvmStatic
    fun registerComponents(session: Any, platformSpecificSymbolProviders: List<*>) {
        if (session is FirSession) {
            LOG.debug("Registering Lua FIR session components for: $session")
            with(FirLuaSessionFactory) {
                session.registerSourceSessionComponents(emptyContext)
            }
        }
    }

    @JvmStatic
    fun getDefaultImportsProvider(): DefaultImportsProvider {
        return LuaDefaultImportsProvider
    }
}
