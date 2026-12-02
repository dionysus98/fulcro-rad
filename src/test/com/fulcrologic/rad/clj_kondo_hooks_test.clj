(ns com.fulcrologic.rad.clj-kondo-hooks-test
  (:require
    [clj-kondo.core :as clj-kondo]
    [clojure.test :refer [deftest is]]))

(deftest defoption-documentation
  (doseq [lang [:clj :cljs]]
    (let [result (with-in-str
                   "(ns example.foo-options
                      (:require [com.fulcrologic.rad.options-util :refer [defoption]]))
                    (defoption bar \"An option\")
                    (defoption undocumented)"
                   (clj-kondo/run!
                     {:lint       ["-"]
                      :lang       lang
                      :cache      false
                      :config-dir "src/clj-kondo/clj-kondo.exports/com.fulcrologic/fulcro-rad"
                      :config     {:output {:analysis true}}}))
          definitions (get-in result [:analysis :var-definitions])
          by-name     (into {} (map (juxt :name identity)) definitions)]
      (is (= "An option" (:doc (by-name 'bar))))
      (is (= "" (:doc (by-name 'undocumented))))
      (is (empty? (filter #(= :error (:level %)) (:findings result)))))))
