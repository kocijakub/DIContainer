import java.lang.reflect.Constructor;
import java.lang.reflect.InvocationTargetException;
import java.util.HashMap;
import java.util.Map;

public class DIContainerImpl implements DIContainer {

    Map<Class <?>, Class<?>> singletonDefinitions = new HashMap<>();
    Map<Class <?>, Object > singletonContainer = new HashMap<>();
    Map<Class <?>, Class <?>> transientContainer = new HashMap<>();


    //funkce pro rekurzivni vytvareni instance se spravnyma parametrama
    private <T> T createInstance(Class<T> impl){
        try {
            Constructor<?> c = impl.getDeclaredConstructors()[0];

            c.setAccessible(true);

            Class<?>[] types = c.getParameterTypes();

            Object[] parameters = new Object[types.length];

            for (int i = 0; i < parameters.length; i++) {
                parameters[i] = resolve(types[i]);
            }

            return (T) c.newInstance(parameters);

        } catch (InvocationTargetException e) {
            throw new RuntimeException(e);
        } catch (InstantiationException e) {
            throw new RuntimeException(e);
        } catch (IllegalAccessException e) {
            throw new RuntimeException(e);
        }
    }
    @Override
    public <T> void registerSingleton(Class<T> abstraction, Class<? extends T> implementation) {
        if(!singletonDefinitions.containsKey(abstraction)){
            singletonDefinitions.put(abstraction, implementation);
        }
    }

    @Override
    public <T> void registerTransient(Class<T> abstraction, Class<? extends T> implementation) {
        if(!transientContainer.containsKey(abstraction)){
            transientContainer.put(abstraction, implementation);
        }
    }

    @Override
    public <T> void registerInstance(Class<T> abstraction, T instance) {
        singletonContainer.put(abstraction, instance);
    }

    @Override
    public <T> T resolve(Class<T> abstraction) {

        // pokud uz existuje instance singletonu
        if (singletonContainer.containsKey(abstraction)){
            return (T) singletonContainer.get(abstraction);
        }

        //pokud existuje reference ale bez instance
        if (singletonDefinitions.containsKey(abstraction)){
            Class<?> impl = singletonDefinitions.get(abstraction);

            T inst = (T) createInstance(impl);

            singletonContainer.put(abstraction, inst);

            return inst;
        }

        if (transientContainer.containsKey(abstraction)){
            Class<?> impl = transientContainer.get(abstraction);
            return (T) createInstance(impl);
        }

        return null;
    }

    @Override
    public boolean isRegistered(Class<?> abstraction) {
        return singletonContainer.containsKey(abstraction) || transientContainer.containsKey(abstraction);
    }
}