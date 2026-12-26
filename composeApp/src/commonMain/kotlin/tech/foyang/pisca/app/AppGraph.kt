package tech.foyang.pisca.app

import org.koin.core.KoinApplication
import org.koin.dsl.koinApplication

/**
 * Le graphe de l'app, **un seul par processus** : il tient la base et le fichier d'apparence, qui ne
 * supportent pas d'être ouverts deux fois. Le point d'entrée de chaque plateforme le crée et le garde ;
 * [App] le reçoit et ne le construit jamais, car une activité se recrée (rotation, clair/sombre, taille
 * de police) dans le même processus.
 */
public class AppGraph(
    storage: AppStorage,
) {
    internal val koin: KoinApplication = koinApplication { modules(appModule(storage)) }
}
